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
    const val TYPE_ALARM = "alarm"
    const val TYPE_PIN = "pin"
    const val TYPE_SILENT_ON = "silent_on"
    const val TYPE_SILENT_OFF = "silent_off"
    const val TYPE_KERAHAT = "kerahat"
    const val TYPE_CUMA = "cuma"
    const val TYPE_DAILY = "daily"

    /** Günün ayeti/hadisi/duası bildirimi (varsayılan açık, her sabah 08:30). */
    fun dailyEnabled(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean("daily_notif", true)
    fun setDailyEnabled(c: Context, on: Boolean) =
        c.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean("daily_notif", on).apply()

    /** Cuma hatırlatması açık mı (varsayılan açık). */
    fun cumaEnabled(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean("cuma_notif", true)
    fun setCumaEnabled(c: Context, on: Boolean) =
        c.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean("cuma_notif", on).apply()

    /** Kerahat bildirimi açık mı (varsayılan açık). */
    fun kerahatEnabled(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean("kerahat_notif", true)
    fun setKerahatEnabled(c: Context, on: Boolean) =
        c.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean("kerahat_notif", on).apply()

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

        schedulePinSwitch(context, days, settings.pinned)

        // Günün ayeti / hadisi / duası: her sabah 08:30
        for (dayIdx in 0 until DAYS) {
            val code = 2200 + dayIdx
            val date = java.time.LocalDate.now().plusDays(dayIdx.toLong())
            val t = date.atTime(8, 30).atZone(java.time.ZoneId.systemDefault())
            if (dailyEnabled(context) && t.isAfter(now)) set(context, code, t.toInstant().toEpochMilli(), Vakit.GUNES, TYPE_DAILY, date.toString(), "", 0)
            else cancel(context, code)
        }

        // Cuma hatırlatması: cuma günü öğleden 2 saat önce (en erken 08:30)
        for (dayIdx in 0 until DAYS) {
            val day = days.getOrNull(dayIdx)
            val code = 2100 + dayIdx
            val date = day?.let { java.time.LocalDate.parse(it.date) }
            if (cumaEnabled(context) && day != null && date?.dayOfWeek == java.time.DayOfWeek.FRIDAY) {
                val ogle = day.at(Vakit.OGLE)
                var t = ogle.minusHours(2)
                val early = ogle.withHour(8).withMinute(30)
                if (t.isBefore(early)) t = early
                if (t.isAfter(now)) set(context, code, t.toInstant().toEpochMilli(), Vakit.OGLE, TYPE_CUMA, day.date, day.timeText(Vakit.OGLE), 0)
                else cancel(context, code)
            } else cancel(context, code)
        }

        // Kerahat vakitleri: başlangıçta uyarı
        val kerahatOn = kerahatEnabled(context)
        for (dayIdx in 0 until DAYS) {
            val day = days.getOrNull(dayIdx)
            val list = day?.let { app.namaztakip.content.Nafile.kerahat(it) } ?: emptyList()
            for (i in 0 until 3) {
                val code = 2000 + dayIdx * 10 + i
                val k = list.getOrNull(i)
                if (kerahatOn && day != null && k != null && k.start.isAfter(now)) {
                    set(context, code, k.start.toInstant().toEpochMilli(), Vakit.GUNES, TYPE_KERAHAT, day.date,
                        k.end.toLocalTime().toString().take(5), i)
                } else cancel(context, code)
            }
        }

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

                val alarmCode = requestCode(dayIdx, v, TYPE_ALARM)
                val alarmMin = settings.alarmMinutes[v] ?: -1
                val alarmTime = time.minusMinutes(alarmMin.coerceAtLeast(0).toLong())
                if (alarmMin >= 0 && alarmTime.isAfter(now)) {
                    set(context, alarmCode, alarmTime.toInstant().toEpochMilli(), v, TYPE_ALARM, day.date, day.timeText(v), alarmMin)
                } else {
                    cancel(context, alarmCode)
                }

                // Otomatik sessiz: Cuma öğlesi ve/veya tüm namaz vakitleri
                val onCode = requestCode(dayIdx, v, TYPE_SILENT_ON)
                val offCode = requestCode(dayIdx, v, TYPE_SILENT_OFF)
                val isFridayNoon = v == Vakit.OGLE && time.dayOfWeek == java.time.DayOfWeek.FRIDAY
                val silence = v.isPrayer && (settings.silentAll || (settings.silentFriday && isFridayNoon))
                val offTime = time.plusMinutes(settings.silentMinutes.toLong())
                if (silence && offTime.isAfter(now)) {
                    if (time.isAfter(now)) {
                        set(context, onCode, time.toInstant().toEpochMilli(), v, TYPE_SILENT_ON, day.date, day.timeText(v), settings.silentMinutes)
                    } else cancel(context, onCode)
                    set(context, offCode, offTime.toInstant().toEpochMilli(), v, TYPE_SILENT_OFF, day.date, day.timeText(v), 0)
                } else {
                    cancel(context, onCode)
                    // Açılmış bir sessizi yarıda bırakmamak için kapatma alarmı sadece ayar kapalıysa iptal edilmez.
                    if (!silence) cancel(context, offCode)
                }
            }
        }
    }

    private fun requestCode(dayIdx: Int, v: Vakit, type: String) =
        1000 + dayIdx * 100 + v.ordinal * 10 + when (type) {
            TYPE_AT -> 0
            TYPE_BEFORE -> 1
            TYPE_ALARM -> 2
            TYPE_SILENT_ON -> 3
            else -> 4
        }

    private const val SNOOZE_CODE = 3000
    private const val PIN_CODE = 3001

    /** Sabit bildirimin, vakte 1 saat kala canlı geri sayıma geçmesi için. */
    private fun schedulePinSwitch(context: Context, days: List<app.namaztakip.data.PrayerDay>, pinned: Boolean) {
        val next = app.namaztakip.data.Repository.nextEvent(days)
        val switchAt = next?.time?.minusMinutes(60)
        if (!pinned || next == null || switchAt == null || !switchAt.isAfter(ZonedDateTime.now())) {
            cancel(context, PIN_CODE)
            return
        }
        set(context, PIN_CODE, switchAt.toInstant().toEpochMilli(), next.vakit, TYPE_PIN, next.day.date, next.day.timeText(next.vakit), 60)
    }

    /** Alarmı X dakika sonra tekrar çaldırır. */
    fun snooze(context: Context, v: Vakit, date: String, timeText: String, minutes: Int = 5) {
        val at = System.currentTimeMillis() + minutes * 60_000L
        set(context, SNOOZE_CODE, at, v, TYPE_ALARM, date, timeText, -2)
    }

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
            if (type == TYPE_ALARM && canScheduleExact(context)) {
                // Çalar saat: sistem durum çubuğunda alarm simgesi gösterir, Doze'da bile tam vaktinde çalar.
                val show = PendingIntent.getActivity(
                    context, 0, Intent(context, app.namaztakip.ui.AppActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE,
                )
                am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, show), pi)
            } else if (canScheduleExact(context)) {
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
