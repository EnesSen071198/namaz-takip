package app.namaztakip.alarm

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.namaztakip.NamazApp
import app.namaztakip.R
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.ui.MainActivity
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Bildirim çubuğunda sabit duran vakit bildirimi (varsayılan açık).
 * Kapalı hâlde: sıradaki vakit + canlı geri sayım. Açık hâlde: günün 6 vakti, kılınanlar ✓.
 * Geri sayım sistemin Chronometer bileşeniyle akar, sürekli güncelleme gerektirmez.
 */
object PinnedNotification {
    const val ID = 77

    private val cells = listOf(
        Vakit.IMSAK to Triple(R.id.n_label_imsak, R.id.n_time_imsak, R.id.n_check_imsak),
        Vakit.GUNES to Triple(R.id.n_label_gunes, R.id.n_time_gunes, R.id.n_check_gunes),
        Vakit.OGLE to Triple(R.id.n_label_ogle, R.id.n_time_ogle, R.id.n_check_ogle),
        Vakit.IKINDI to Triple(R.id.n_label_ikindi, R.id.n_time_ikindi, R.id.n_check_ikindi),
        Vakit.AKSAM to Triple(R.id.n_label_aksam, R.id.n_time_aksam, R.id.n_check_aksam),
        Vakit.YATSI to Triple(R.id.n_label_yatsi, R.id.n_time_yatsi, R.id.n_check_yatsi),
    )

    @SuppressLint("MissingPermission")
    suspend fun update(context: Context) {
        val nm = NotificationManagerCompat.from(context)
        val repo = context.repo
        val settings = repo.settings.current()
        if (!settings.pinned || !nm.areNotificationsEnabled()) {
            nm.cancel(ID)
            return
        }
        val days = repo.upcomingDays(2)
        val next = Repository.nextEvent(days)
        if (next == null) {
            nm.cancel(ID)
            return
        }
        val todayStr = LocalDate.now().toString()
        val today = days.firstOrNull { it.date == todayStr } ?: next.day
        val prayed = repo.prayedOn(today.date)
        val count = Vakit.prayers.count { it in prayed }
        val remaining = next.time.toInstant().toEpochMilli() - System.currentTimeMillis()
        val nextLabel = "${next.vakit.label} vaktine · ${next.day.timeText(next.vakit)}"
        val countText = "✓ $count/5"

        fun header(v: RemoteViews) {
            v.setTextViewText(R.id.n_next, nextLabel)
            v.setChronometer(R.id.n_countdown, SystemClock.elapsedRealtime() + remaining, null, true)
            v.setChronometerCountDown(R.id.n_countdown, true)
            v.setTextViewText(R.id.n_place, settings.placeLabel)
            v.setTextViewText(R.id.n_count, countText)
        }

        val small = RemoteViews(context.packageName, R.layout.notif_pinned).also(::header)
        val big = RemoteViews(context.packageName, R.layout.notif_pinned_big).also(::header)
        fillTimes(context, big, today, next.vakit.takeIf { next.day.date == today.date }, prayed)

        val builder = NotificationCompat.Builder(context, NamazApp.CHANNEL_PIN)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(nextLabel)
            .setContentText("${settings.placeLabel} · Bugün $count/5")
            .setCustomContentView(small)
            .setCustomBigContentView(big)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setOngoing(true)
            // Android 14+ sabit bildirimleri kaydırarak kapatmaya izin veriyor: kapatılınca hemen geri koy.
            .setDeleteIntent(
                PendingIntent.getBroadcast(
                    context, 901, Intent(context, PinnedRepostReceiver::class.java),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(ContextCompat.getColor(context, R.color.notif_accent))
            .setContentIntent(
                PendingIntent.getActivity(context, 2, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            )

        // İçinde bulunulan vakit henüz işaretlenmediyse "Kıldım" butonu
        val current = Repository.currentVakit(today)
        if (today.date == todayStr && current != null && current.isPrayer && current !in prayed) {
            val pi = PendingIntent.getBroadcast(
                context, 900,
                Intent(context, PrayedReceiver::class.java)
                    .putExtra(PrayedReceiver.EXTRA_DATE, todayStr)
                    .putExtra(PrayedReceiver.EXTRA_VAKIT, current.name),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, "${current.prayerLabel} kıldım ✓", pi)
        }
        try {
            nm.notify(ID, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun fillTimes(context: Context, v: RemoteViews, day: PrayerDay, next: Vakit?, prayed: Set<Vakit>) {
        val accent = ContextCompat.getColor(context, R.color.notif_accent)
        val now = ZonedDateTime.now()
        for ((vakit, ids) in cells) {
            v.setTextViewText(ids.second, day.timeText(vakit))
            if (vakit == next) {
                v.setTextColor(ids.first, accent)
                v.setTextColor(ids.second, accent)
            }
            v.setTextViewText(
                ids.third,
                when {
                    !vakit.isPrayer -> " "
                    vakit in prayed -> "✓"
                    !day.at(vakit).isAfter(now) -> "○"
                    else -> " "
                },
            )
        }
    }
}
