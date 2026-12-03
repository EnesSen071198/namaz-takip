package app.namaztakip.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.widget.WidgetUpdater

/** Vakit / hatırlatma alarmı tetiklendiğinde çalışır. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val vakit = intent.getStringExtra(AlarmScheduler.EXTRA_VAKIT)
            ?.let { runCatching { Vakit.valueOf(it) }.getOrNull() } ?: return
        val type = intent.getStringExtra(AlarmScheduler.EXTRA_TYPE) ?: return
        val date = intent.getStringExtra(AlarmScheduler.EXTRA_DATE) ?: return
        val timeText = intent.getStringExtra(AlarmScheduler.EXTRA_TIME_TEXT) ?: ""
        val trigger = intent.getLongExtra(AlarmScheduler.EXTRA_TRIGGER, 0L)
        val minutes = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTES, 0)

        launchAsync {
            val settings = context.repo.settings.current()
            // Telefon kapalıyken kaçan eski alarmlar için geç bildirim gösterme.
            val tooLate = System.currentTimeMillis() - trigger > 20 * 60_000L
            if (!tooLate) {
                when (type) {
                    AlarmScheduler.TYPE_AT -> if (settings.notifyAt[vakit] == true) {
                        Notifications.cancel(context, Notifications.idBefore(vakit))
                        Notifications.showAt(context, vakit, date, timeText, settings.placeLabel)
                    }
                    AlarmScheduler.TYPE_BEFORE ->
                        Notifications.showBefore(context, vakit, timeText, minutes, settings.placeLabel)
                }
            }
            WidgetUpdater.updateAll(context)
            AlarmScheduler.scheduleAll(context)
            RefreshWorker.enqueueOnce(context)
        }
    }
}

/** Bildirimdeki "Kıldım" butonu. */
class PrayedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val date = intent.getStringExtra(EXTRA_DATE) ?: return
        val vakit = intent.getStringExtra(EXTRA_VAKIT)
            ?.let { runCatching { Vakit.valueOf(it) }.getOrNull() } ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        launchAsync {
            context.repo.setPrayed(date, vakit, true)
            if (notifId >= 0) Notifications.cancel(context, notifId)
            WidgetUpdater.updateAll(context)
        }
    }

    companion object {
        const val EXTRA_DATE = "date"
        const val EXTRA_VAKIT = "vakit"
        const val EXTRA_NOTIF_ID = "notif_id"
    }
}

/** Açılış, saat/saat dilimi değişimi ve exact alarm izni değişiminde alarmları yeniden kurar. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        launchAsync {
            AlarmScheduler.scheduleAll(context)
            WidgetUpdater.updateAll(context)
            RefreshWorker.enqueueOnce(context)
        }
    }
}
