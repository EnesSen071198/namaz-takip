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
import app.namaztakip.ui.MainActivity

object Notifications {
    fun idAt(v: Vakit) = 10 + v.ordinal
    fun idBefore(v: Vakit) = 30 + v.ordinal

    fun showAt(context: Context, v: Vakit, date: String, timeText: String, place: String) {
        val title = if (v == Vakit.GUNES) "Güneş doğdu" else "${v.prayerLabel} namazı vakti girdi"
        val text = if (v == Vakit.GUNES) "Sabah namazı vakti çıktı · $timeText" else "$timeText · $place"
        val builder = base(context, NamazApp.CHANNEL_VAKIT, title, text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
        if (v.isPrayer) {
            builder.addAction(0, "Kıldım ✓", prayedIntent(context, date, v, idAt(v)))
        }
        notify(context, idAt(v), builder)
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
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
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
