package app.namaztakip.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import app.namaztakip.R
import app.namaztakip.alarm.PrayedReceiver
import app.namaztakip.alarm.launchAsync
import app.namaztakip.data.AppSettings
import app.namaztakip.data.NextEvent
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.ui.AppActivity
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class NextPrayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { WidgetUpdater.updateAll(context) }
    }
}

class RamazanWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { WidgetUpdater.updateAll(context) }
    }
}

class TimesWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { WidgetUpdater.updateAll(context) }
    }
}

/**
 * Widget'ları yeniden çizer. Geri sayım, sistemin Chronometer bileşeniyle yapılır:
 * saniyede bir güncelleme gerekmez, pil harcamaz. Vakit girince alarm widget'ı yeniler.
 */
object WidgetUpdater {
    private class CellIds(val cell: Int, val label: Int, val time: Int, val check: Int)

    private val cells = mapOf(
        Vakit.IMSAK to CellIds(R.id.cell_imsak, R.id.label_imsak, R.id.time_imsak, R.id.check_imsak),
        Vakit.GUNES to CellIds(R.id.cell_gunes, R.id.label_gunes, R.id.time_gunes, R.id.check_gunes),
        Vakit.OGLE to CellIds(R.id.cell_ogle, R.id.label_ogle, R.id.time_ogle, R.id.check_ogle),
        Vakit.IKINDI to CellIds(R.id.cell_ikindi, R.id.label_ikindi, R.id.time_ikindi, R.id.check_ikindi),
        Vakit.AKSAM to CellIds(R.id.cell_aksam, R.id.label_aksam, R.id.time_aksam, R.id.check_aksam),
        Vakit.YATSI to CellIds(R.id.cell_yatsi, R.id.label_yatsi, R.id.time_yatsi, R.id.check_yatsi),
    )

    /** Widget'ları ve sabit bildirimi birlikte tazeler (her alarm, açılış ve işaretlemede çağrılır). */
    suspend fun updateAll(context: Context) {
        app.namaztakip.alarm.PinnedNotification.update(context)
        runCatching { ContentWidgets.updateAll(context) }
        runCatching { GunWidget.updateAll(context) }
        val manager = AppWidgetManager.getInstance(context)
        val nextIds = manager.getAppWidgetIds(ComponentName(context, NextPrayerWidget::class.java))
        val timesIds = manager.getAppWidgetIds(ComponentName(context, TimesWidget::class.java))
        val ramazanIds = manager.getAppWidgetIds(ComponentName(context, RamazanWidget::class.java))
        if (nextIds.isEmpty() && timesIds.isEmpty() && ramazanIds.isEmpty()) return

        val repo = context.repo
        val settings = repo.settings.current()
        val days = repo.upcomingDays(2)
        if (ramazanIds.isNotEmpty()) manager.updateAppWidget(ramazanIds, buildRamazan(context, days, settings))
        val next = Repository.nextEvent(days)
        val today = LocalDate.now().toString()
        val prayedToday = repo.prayedOn(today)

        if (nextIds.isNotEmpty()) {
            manager.updateAppWidget(nextIds, buildNext(context, next, settings, prayedToday))
        }
        if (timesIds.isNotEmpty()) {
            val day = days.firstOrNull { it.date == today } ?: next?.day ?: days.firstOrNull()
            val prayedForDay = if (day == null || day.date == today) prayedToday else repo.prayedOn(day.date)
            manager.updateAppWidget(timesIds, buildTimes(context, next, day, settings, prayedForDay))
        }
    }

    private fun openApp(context: Context) = PendingIntent.getActivity(
        context, 1, Intent(context, AppActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
    )

    private fun RemoteViews.setCountdown(next: NextEvent) {
        val remaining = next.time.toInstant().toEpochMilli() - System.currentTimeMillis()
        setChronometer(R.id.countdown, SystemClock.elapsedRealtime() + remaining, null, true)
        setChronometerCountDown(R.id.countdown, true)
        setViewVisibility(R.id.countdown, View.VISIBLE)
    }

    private fun buildNext(context: Context, next: NextEvent?, s: AppSettings, prayed: Set<Vakit>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_next)
        views.setOnClickPendingIntent(R.id.root, openApp(context))
        views.setTextViewText(R.id.count, "✓ ${Vakit.prayers.count { it in prayed }}/5")
        if (next == null) {
            views.setTextViewText(R.id.title, "Salahly")
            views.setViewVisibility(R.id.countdown, View.GONE)
            views.setTextViewText(R.id.subtitle, if (s.hasLocation) "Vakitleri yüklemek için açın" else "Konum seçin")
        } else {
            views.setTextViewText(R.id.title, "${next.vakit.label} vaktine")
            views.setCountdown(next)
            views.setTextViewText(R.id.subtitle, "${next.day.timeText(next.vakit)} · ${s.placeLabel}")
        }
        return views
    }

    /** Ramazan'da iftara/sahura geri sayım; Ramazan dışında Ramazan'a kalan gün ve bugünkü sahur/iftar saatleri. */
    private fun buildRamazan(context: Context, days: List<PrayerDay>, s: AppSettings): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_ramazan)
        views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(
            context, 3, Intent(context, AppActivity::class.java).putExtra("tab", "RAMAZAN"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        ))
        val todayDate = LocalDate.now()
        val today = days.firstOrNull { it.date == todayDate.toString() }
        val range = app.namaztakip.ui.RamazanTakvim.range(todayDate)
        val inRamadan = range != null && !todayDate.isBefore(range.first) && todayDate.isBefore(range.second)
        if (today == null) {
            views.setTextViewText(R.id.title, "🌙 Ramazan")
            views.setTextViewText(R.id.count, "")
            views.setViewVisibility(R.id.countdown, View.GONE)
            views.setTextViewText(R.id.subtitle, if (s.hasLocation) "Vakitleri yüklemek için açın" else "Konum seçin")
            return views
        }
        val now = ZonedDateTime.now()
        val imsak = today.at(Vakit.IMSAK)
        val iftar = today.at(Vakit.AKSAM)
        val tomorrow = days.firstOrNull { it.date > today.date }
        val (label, target) = when {
            now.isBefore(imsak) -> "Sahura kalan" to imsak
            now.isBefore(iftar) -> "İftara kalan" to iftar
            else -> "Sahura kalan" to tomorrow?.at(Vakit.IMSAK)
        }
        if (inRamadan) {
            val dayNo = java.time.temporal.ChronoUnit.DAYS.between(range!!.first, todayDate) + 1
            views.setTextViewText(R.id.title, "🌙 $label")
            views.setTextViewText(R.id.count, "$dayNo. gün")
            if (target != null) {
                val remaining = target.toInstant().toEpochMilli() - System.currentTimeMillis()
                views.setChronometer(R.id.countdown, SystemClock.elapsedRealtime() + remaining, null, true)
                views.setChronometerCountDown(R.id.countdown, true)
                views.setViewVisibility(R.id.countdown, View.VISIBLE)
            } else views.setViewVisibility(R.id.countdown, View.GONE)
        } else {
            val left = range?.let { java.time.temporal.ChronoUnit.DAYS.between(todayDate, it.first) }
            views.setTextViewText(R.id.title, if (left != null && left > 0) "🌙 Ramazan'a $left gün" else "🌙 Ramazan")
            views.setTextViewText(R.id.count, "")
            views.setViewVisibility(R.id.countdown, View.GONE)
        }
        views.setTextViewText(R.id.subtitle, "Sahur ${today.imsak} · İftar ${today.aksam}")
        return views
    }

    private fun buildTimes(
        context: Context, next: NextEvent?, day: PrayerDay?, s: AppSettings, prayed: Set<Vakit>,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_times)
        views.setOnClickPendingIntent(R.id.header, openApp(context))
        views.setTextViewText(R.id.place, s.placeLabel)
        views.setTextViewText(
            R.id.date,
            day?.let {
                val d = LocalDate.parse(it.date).format(DateTimeFormatter.ofPattern("d MMMM EEEE", Locale.forLanguageTag("tr-TR")))
                if (it.hijri.isNotBlank()) "$d · ${it.hijri}" else d
            } ?: "",
        )
        val normal = ContextCompat.getColor(context, R.color.widget_text)
        val dim = ContextCompat.getColor(context, R.color.widget_dim)
        val accent = ContextCompat.getColor(context, R.color.widget_accent)
        val now = ZonedDateTime.now()

        for ((v, ids) in cells) {
            val highlight = next != null && next.vakit == v && next.day.date == day?.date
            views.setTextViewText(ids.time, day?.timeText(v) ?: "--:--")
            views.setTextColor(ids.time, if (highlight) accent else normal)
            views.setTextColor(ids.label, if (highlight) accent else dim)
            views.setInt(ids.cell, "setBackgroundResource", if (highlight) R.drawable.widget_pill else R.drawable.widget_cell)

            val entered = day != null && !day.at(v).isAfter(now)
            views.setTextViewText(
                ids.check,
                when {
                    !v.isPrayer -> " "
                    v in prayed -> "✓"
                    entered -> "○"
                    else -> " "
                },
            )
            // Girmiş bir vakte dokununca "kıldım" işaretlenir/kaldırılır; diğerleri uygulamayı açar.
            val click = if (v.isPrayer && entered && day != null) {
                PendingIntent.getBroadcast(
                    context, 800 + v.ordinal,
                    Intent(context, PrayedReceiver::class.java)
                        .putExtra(PrayedReceiver.EXTRA_DATE, day.date)
                        .putExtra(PrayedReceiver.EXTRA_VAKIT, v.name)
                        .putExtra(PrayedReceiver.EXTRA_TOGGLE, true),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            } else openApp(context)
            views.setOnClickPendingIntent(ids.cell, click)
        }
        if (next == null) {
            views.setTextViewText(R.id.next_label, "")
            views.setViewVisibility(R.id.countdown, View.GONE)
        } else {
            views.setTextViewText(R.id.next_label, next.vakit.label)
            views.setCountdown(next)
        }
        return views
    }
}
