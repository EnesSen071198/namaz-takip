package app.namaztakip.alarm

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.namaztakip.NamazApp
import app.namaztakip.R
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.ui.MainActivity
import java.time.LocalDate

/**
 * Bildirim panelinde sabit duran "sıradaki vakit" bildirimi.
 * Vakte 1 saatten fazla varsa vakit saatini, 1 saatten az kaldıysa canlı dakika:saniye geri sayımını gösterir.
 */
object PinnedNotification {
    const val ID = 77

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
        val today = LocalDate.now().toString()
        val prayed = repo.prayedOn(today)
        val count = Vakit.prayers.count { it in prayed }
        val nextMillis = next.time.toInstant().toEpochMilli()
        val remainingMin = (nextMillis - System.currentTimeMillis()) / 60_000
        val timeText = next.day.timeText(next.vakit)

        val builder = NotificationCompat.Builder(context, NamazApp.CHANNEL_PIN)
            .setSmallIcon(R.drawable.ic_notif)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 2, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
                )
            )

        if (remainingMin < 60) {
            builder.setContentTitle("${next.vakit.label} vaktine ${remainingMin + 1} dk'dan az kaldı")
                .setContentText("Vakit $timeText · ${settings.placeLabel} · Bugün $count/5")
                .setWhen(nextMillis)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            val h = remainingMin / 60
            val m = remainingMin % 60
            builder.setContentTitle("Sıradaki: ${next.vakit.label} $timeText")
                .setContentText("${settings.placeLabel} · Bugün $count/5 kılındı")
                .setSubText(if (m == 0L) "$h sa" else "$h sa $m dk")
                .setShowWhen(false)
        }

        // İçinde bulunulan vakit henüz işaretlenmediyse "Kıldım" butonu
        val todayDay = days.firstOrNull { it.date == today }
        val current = todayDay?.let { Repository.currentVakit(it) }
        if (current != null && current.isPrayer && current !in prayed) {
            val pi = PendingIntent.getBroadcast(
                context, 900,
                Intent(context, PrayedReceiver::class.java)
                    .putExtra(PrayedReceiver.EXTRA_DATE, today)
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
}
