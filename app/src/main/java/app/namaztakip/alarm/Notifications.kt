package app.namaztakip.alarm

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.namaztakip.NamazApp
import app.namaztakip.R
import app.namaztakip.data.Vakit
import app.namaztakip.ui.AppActivity

object Notifications {
    fun idAt(v: Vakit) = 10 + v.ordinal
    fun idBefore(v: Vakit) = 30 + v.ordinal
    const val ID_ALARM = 99
    const val ID_SILENT = 98

    fun showSilent(context: Context, v: Vakit, minutes: Int, mode: Int) {
        val what = if (mode == android.media.AudioManager.RINGER_MODE_SILENT) "sessize" else "titreşime"
        val title = if (v == Vakit.OGLE && java.time.LocalDate.now().dayOfWeek == java.time.DayOfWeek.FRIDAY) {
            "Cuma namazı: telefon $what alındı"
        } else "${v.prayerLabel} namazı: telefon $what alındı"
        val b = base(context, NamazApp.CHANNEL_BEFORE, title, "$minutes dk sonra eski haline dönecek")
            .setSilent(true)
            .setOngoing(true)
        notify(context, ID_SILENT, b)
    }

    /** Alarm başlığı: "İmsak vaktine 30 dk kaldı" / "Öğle vakti girdi" */
    fun alarmTitle(v: Vakit, minutes: Int): String = when {
        minutes == -2 -> "${v.label} alarmı (ertelendi)"
        minutes > 0 && v == Vakit.IMSAK -> "Sahur / sabah: imsaka $minutes dk kaldı"
        minutes > 0 -> "${v.label} vaktine $minutes dk kaldı"
        v == Vakit.GUNES -> "Güneş doğuyor"
        else -> "${v.prayerLabel} namazı vakti girdi"
    }

    /**
     * Çalar saat: tam ekran açılır (kilit ekranında bile), ses "kapat" denene kadar tekrar eder (FLAG_INSISTENT).
     */
    @SuppressLint("MissingPermission")
    fun showAlarm(context: Context, v: Vakit, date: String, timeText: String, minutes: Int) {
        val fullScreen = PendingIntent.getActivity(
            context, 700,
            Intent(context, app.namaztakip.ui.AlarmActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
                .putExtra(AlarmActionReceiver.EXTRA_VAKIT, v.name)
                .putExtra(AlarmActionReceiver.EXTRA_DATE, date)
                .putExtra(AlarmActionReceiver.EXTRA_TIME_TEXT, timeText)
                .putExtra("minutes", minutes),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, Sounds.alarmChannel(context))
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(alarmTitle(v, minutes))
            .setContentText("${v.label}: $timeText")
            .apply { if (v.isPrayer && minutes == 0 && EzanDuasi.textEnabled(context)) setStyle(duaStyle(v.label)) }
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreen, true)
            .setContentIntent(fullScreen)
            .addAction(0, "Kapat", alarmAction(context, AlarmActionReceiver.ACTION_DISMISS, v, date, timeText))
            .addAction(0, "5 dk ertele", alarmAction(context, AlarmActionReceiver.ACTION_SNOOZE, v, date, timeText))
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        val n = builder.build()
        n.flags = n.flags or android.app.Notification.FLAG_INSISTENT
        try {
            nm.notify(ID_ALARM, n)
        } catch (_: SecurityException) {
        }
    }

    private fun alarmAction(context: Context, action: String, v: Vakit, date: String, timeText: String): PendingIntent =
        PendingIntent.getBroadcast(
            context, if (action == AlarmActionReceiver.ACTION_SNOOZE) 601 else 600,
            Intent(context, AlarmActionReceiver::class.java)
                .setAction(action)
                .putExtra(AlarmActionReceiver.EXTRA_VAKIT, v.name)
                .putExtra(AlarmActionReceiver.EXTRA_DATE, date)
                .putExtra(AlarmActionReceiver.EXTRA_TIME_TEXT, timeText),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun showAt(context: Context, v: Vakit, date: String, timeText: String, place: String) {
        val title = if (v == Vakit.GUNES) "Güneş doğdu" else "${place.substringAfterLast(", ").trim().ifEmpty { place }}: ${v.prayerLabel} ezanı vakti girdi"
        val dua = v.isPrayer && EzanDuasi.textEnabled(context)
        val text = if (v == Vakit.GUNES) "Sabah namazı vakti çıktı · $timeText" else "$timeText · $place" + (if (dua) " · 🤲 ezan duası için aşağı çek" else "")
        val builder = base(context, Sounds.vakitChannel(context), title, text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
        if (dua) builder.setStyle(duaStyle(v.prayerLabel)).setContentIntent(duaIntent(context)).addAction(0, "🤲 Duayı aç", duaIntent(context))
        if (v.isPrayer) {
            builder.addAction(0, "Kıldım ✓", prayedIntent(context, date, v, idAt(v)))
        }
        notify(context, idAt(v), builder)
    }

    /** Bildirim açılınca görünen kısa metin: okunuş ve anlam. Tamamı (Arapçasıyla) "Duayı aç" ile uygulamada. */
    private fun duaStyle(head: String) = NotificationCompat.BigTextStyle()
        .setBigContentTitle("🤲 Ezan duası · $head")
        .bigText("${EzanDuasi.OKUNUS}\n\n${EzanDuasi.MEAL}")

    fun duaIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 950,
        Intent(context, AppActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra("tab", "EXPLORE").putExtra("section", "DUALAR").putExtra("dua", "Ezan duası"),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Ayarlar'daki deneme düğmesi: şimdi örnek bir vakit bildirimi gösterir. */
    fun testAt(context: Context, place: String) {
        val now = java.time.LocalTime.now()
        showAt(context, Vakit.OGLE, java.time.LocalDate.now().toString(), "%02d:%02d".format(now.hour, now.minute), place)
    }

    fun showBefore(context: Context, v: Vakit, timeText: String, minutes: Int, place: String) {
        val title = if (v == Vakit.GUNES) {
            "Sabah namazının çıkmasına $minutes dk kaldı"
        } else {
            "${v.label} vaktine $minutes dk kaldı"
        }
        val text = "${v.label}: $timeText · $place"
        notify(context, idBefore(v), base(context, NamazApp.CHANNEL_BEFORE, title, text))
    }

    /** Kerahat vakti başladı: bu sürede namaz kılınmaz. */
    fun showKerahat(context: Context, index: Int, endText: String) {
        val name = when (index) { 0 -> "Güneş doğuyor"; 1 -> "Güneş tepede (istiva)"; else -> "Güneş batıyor" }
        val text = if (index == 2) "$endText'e kadar namaz kılınmaz. O günün ikindisi kılınmadıysa kılınabilir."
            else "$endText'e kadar namaz kılınmaz."
        notify(context, 60 + index, base(context, NamazApp.CHANNEL_KERAHAT, "⚠️ Kerahat vakti · $name", text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setTimeoutAfter(50 * 60_000L))
    }

    /** Her sabah günün ayeti, hadisi veya duası (sırayla). */
    fun showDaily(context: Context) {
        val date = java.time.LocalDate.now()
        val kind = app.namaztakip.data.DailyKind.entries[date.dayOfYear % 3]
        val d = app.namaztakip.data.DailyContent.forDate(kind, date)
        val text = "${d.text}\n— ${d.source}"
        notify(context, 71, base(context, NamazApp.CHANNEL_DAILY, "📖 ${kind.title}", text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setTimeoutAfter(14 * 60 * 60_000L))
    }

    /** Cuma sabahı hatırlatma. */
    fun showCuma(context: Context, ogleText: String) {
        val text = "Bugün Cuma. Kehf sûresini okumayı, bol salavat getirmeyi unutma. Cuma namazı öğle vaktinde ($ogleText). Gusül almak, güzel kokular sürünmek ve erken gitmek sünnettir."
        notify(context, 70, base(context, NamazApp.CHANNEL_CUMA, "🕌 Hayırlı Cumalar", text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setTimeoutAfter(8 * 60 * 60_000L))
    }

    fun cancel(context: Context, id: Int) = NotificationManagerCompat.from(context).cancel(id)

    private fun base(context: Context, channel: String, title: String, text: String) =
        NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 0,
                    Intent(context, AppActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )

    private fun prayedIntent(context: Context, date: String, v: Vakit, notifId: Int): PendingIntent {
        val intent = Intent(context, PrayedReceiver::class.java)
            .putExtra(PrayedReceiver.EXTRA_DATE, date)
            .putExtra(PrayedReceiver.EXTRA_VAKIT, v.name)
            .putExtra(PrayedReceiver.EXTRA_NOTIF_ID, notifId)
        return PendingIntent.getBroadcast(
            context, 500 + v.ordinal, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    @SuppressLint("MissingPermission")
    private fun notify(context: Context, id: Int, builder: NotificationCompat.Builder) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        try {
            nm.notify(id, builder.build())
        } catch (_: SecurityException) {
        }
    }
}
