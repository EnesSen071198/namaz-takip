package app.namaztakip.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import java.time.ZonedDateTime

/**
 * Bugün ve yarın için tüm vakit alarmlarını kurar.
 * - AT: vakit girişi (bildirim açıksa bildirim + her durumda widget yenileme)
 * - BEFORE: vakte X dakika kala hatırlatma
 * Her alarm tetiklendiğinde zincir yeniden kurulur; böylece hep önümüzdeki ~24-48 saat kapalı kalmaz.
 */
object AlarmScheduler {
    const val TYPE_AT = "at"
    const val TYPE_BEFORE = "before"

    const val EXTRA_VAKIT = "vakit"
    const val EXTRA_TYPE = "type"
    const val EXTRA_DATE = "date"
    const val EXTRA_TIME_TEXT = "time_text"
    const val EXTRA_TRIGGER = "trigger"
    const val EXTRA_MINUTES = "minutes"

    private const val DAYS = 2

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(AlarmManager::class.java)
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    }

    suspend fun scheduleAll(context: Context) {
        val repo = context.repo
        val settings = repo.settings.current()
        val days = repo.upcomingDays(DAYS)
        val now = ZonedDateTime.now()

        for (dayIdx in 0 until DAYS) {
            val day = days.getOrNull(dayIdx)
            for (v in Vakit.entries) {
                val atCode = requestCode(dayIdx, v, TYPE_AT)
                val beforeCode = requestCode(dayIdx, v, TYPE_BEFORE)
                if (day == null) {
                    cancel(context, atCode); cancel(context, beforeCode)
                    continue
                }
                val time = day.at(v)
                if (time.isAfter(now)) {
                    set(context, atCode, time.toInstant().toEpochMilli(), v, TYPE_AT, day.date, day.timeText(v), 0)
                } else {
                    cancel(context, atCode)
                }

                val minutes = settings.minutesBefore[v] ?: 0
                val beforeTime = time.minusMinutes(minutes.toLong())
                if (minutes > 0 && beforeTime.isAfter(now)) {
                    set(context, beforeCode, beforeTime.toInstant().toEpochMilli(), v, TYPE_BEFORE, day.date, day.timeText(v), minutes)
                } else {
                    cancel(context, beforeCode)
                }
            }
        }
    }

    private fun requestCode(dayIdx: Int, v: Vakit, type: String) =
        1000 + dayIdx * 100 + v.ordinal * 10 + if (type == TYPE_AT) 0 else 1

    private fun baseIntent(context: Context) = Intent(context, AlarmReceiver::class.java)

    private fun set(
        context: Context, code: Int, triggerAt: Long, v: Vakit, type: String,
        date: String, timeText: String, minutes: Int,
    ) {
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = baseIntent(context)
            .putExtra(EXTRA_VAKIT, v.name)
            .putExtra(EXTRA_TYPE, type)
            .putExtra(EXTRA_DATE, date)
            .putExtra(EXTRA_TIME_TEXT, timeText)
            .putExtra(EXTRA_TRIGGER, triggerAt)
            .putExtra(EXTRA_MINUTES, minutes)
        val pi = PendingIntent.getBroadcast(
            context, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                // İzin yoksa Android birkaç dakika gecikmeli tetikleyebilir.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun cancel(context: Context, code: Int) {
        val pi = PendingIntent.getBroadcast(
            context, code, baseIntent(context),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pi)
        pi.cancel()
    }
}
