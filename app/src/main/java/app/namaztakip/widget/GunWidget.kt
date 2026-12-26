package app.namaztakip.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import app.namaztakip.R
import app.namaztakip.content.DiniGunler
import app.namaztakip.ui.AppActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Ana ekrana widget sabitleme: destekleyen başlatıcılarda tek dokunuşla ekler. */
object WidgetPin {
    fun request(context: Context, cls: Class<*>): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        val ok = Build.VERSION.SDK_INT >= 26 && manager.isRequestPinAppWidgetSupported &&
            runCatching { manager.requestPinAppWidget(ComponentName(context, cls), null, null) }.getOrDefault(false)
        android.util.Log.i("Salahly", "pin widget ${cls.simpleName}: supported=${Build.VERSION.SDK_INT >= 26 && manager.isRequestPinAppWidgetSupported} ok=$ok")
        if (ok) {
            Toast.makeText(context, "Açılan pencerede \"Ekle\"ye dokun", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                context,
                "Ana ekranda boş bir yere basılı tutun → Widget'lar → Salahly",
                Toast.LENGTH_LONG,
            ).show()
        }
        return ok
    }

    /** Mübarek gün widget'ı: hangi günün sayılacağını kaydeder, sonra sabitlemeyi ister. */
    fun requestGun(context: Context, index: Int) {
        context.getSharedPreferences(GunWidget.PREFS, Context.MODE_PRIVATE).edit().putInt("pending", index).apply()
        request(context, GunWidget::class.java)
    }
}

/** Seçilen mübarek güne (ya da sıradakine) kaç gün kaldığını gösteren widget. */
class GunWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pending = prefs.getInt("pending", -1)
        if (pending >= 0) {
            val e = prefs.edit()
            ids.filter { !prefs.contains("w_$it") }.forEach { e.putInt("w_$it", pending) }
            e.remove("pending").apply()
        }
        updateAll(context)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        val e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        ids.forEach { e.remove("w_$it") }
        e.apply()
    }

    companion object {
        const val PREFS = "gunwidget"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GunWidget::class.java))
            if (ids.isEmpty()) return
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            ids.forEach { id -> manager.updateAppWidget(id, build(context, prefs.getInt("w_$id", -1))) }
        }

        private fun build(context: Context, index: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_ramazan)
            views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(
                context, 4, Intent(context, AppActivity::class.java).putExtra("tab", "GUNLER"),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ))
            val today = LocalDate.now()
            val chosen = DiniGunler.list.getOrNull(index)?.takeIf { !it.date.plusDays(it.days - 1L).isBefore(today) }
            val g = chosen ?: DiniGunler.next(today)
            views.setViewVisibility(R.id.countdown, View.GONE)
            if (g == null) {
                views.setTextViewText(R.id.title, "📅 Mübarek günler")
                views.setTextViewText(R.id.count, "")
                views.setTextViewText(R.id.subtitle, "Takvim güncellenecek")
                return views
            }
            val left = ChronoUnit.DAYS.between(today, g.date)
            views.setTextViewText(R.id.title, "${g.emoji} ${g.name}")
            views.setTextViewText(R.id.count, if (left <= 0) "Bugün" else "$left gün")
            views.setTextViewText(
                R.id.subtitle,
                g.date.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"))),
            )
            return views
        }
    }
}
