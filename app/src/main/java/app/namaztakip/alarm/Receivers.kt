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
                        EzanDuasi.start(context, vakit, EzanDuasi.soundLengthMs(context))
                    }
                    AlarmScheduler.TYPE_BEFORE ->
                        Notifications.showBefore(context, vakit, timeText, minutes, settings.placeLabel)
                    AlarmScheduler.TYPE_ALARM ->
                        Notifications.showAlarm(context, vakit, date, timeText, minutes)
                    AlarmScheduler.TYPE_KERAHAT -> Notifications.showKerahat(context, minutes, timeText)
                    AlarmScheduler.TYPE_CUMA -> Notifications.showCuma(context, timeText)
                    AlarmScheduler.TYPE_DAILY -> Notifications.showDaily(context)
                }
            }
            when (type) {
                // Sessiz açma/kapama gecikse bile uygulanmalı (kapatma özellikle).
                AlarmScheduler.TYPE_SILENT_ON -> if (!tooLate) {
                    SilentMode.enable(context)?.let { mode ->
                        Notifications.showSilent(context, vakit, minutes, mode)
                    }
                }
                AlarmScheduler.TYPE_SILENT_OFF -> {
                    SilentMode.restore(context)
                    Notifications.cancel(context, Notifications.ID_SILENT)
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
        val toggle = intent.getBooleanExtra(EXTRA_TOGGLE, false)
        launchAsync {
            val newState = if (toggle) vakit !in context.repo.prayedOn(date) else true
            context.repo.setPrayed(date, vakit, newState)
            if (notifId >= 0) Notifications.cancel(context, notifId)
            WidgetUpdater.updateAll(context)
        }
    }

    companion object {
        const val EXTRA_DATE = "date"
        const val EXTRA_VAKIT = "vakit"
        const val EXTRA_NOTIF_ID = "notif_id"
        const val EXTRA_TOGGLE = "toggle"
    }
}

/** Alarm bildirimindeki "Kapat" ve "5 dk ertele" butonları. */
class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Notifications.cancel(context, Notifications.ID_ALARM)
        if (intent.action == ACTION_SNOOZE) {
            val vakit = intent.getStringExtra(EXTRA_VAKIT)
                ?.let { runCatching { Vakit.valueOf(it) }.getOrNull() } ?: return
            AlarmScheduler.snooze(
                context, vakit,
                intent.getStringExtra(EXTRA_DATE) ?: "",
                intent.getStringExtra(EXTRA_TIME_TEXT) ?: "",
            )
        }
    }

    companion object {
        const val ACTION_DISMISS = "app.namaztakip.ALARM_DISMISS"
        const val ACTION_SNOOZE = "app.namaztakip.ALARM_SNOOZE"
        const val EXTRA_VAKIT = "vakit"
        const val EXTRA_DATE = "date"
        const val EXTRA_TIME_TEXT = "time_text"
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

/** Sabit vakit bildirimi kaydırılıp kapatılınca yeniden gösterir (ayar açıksa). */
class PinnedRepostReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        launchAsync { PinnedNotification.update(context) }
    }
}
