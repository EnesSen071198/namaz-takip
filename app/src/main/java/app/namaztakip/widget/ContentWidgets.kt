package app.namaztakip.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import app.namaztakip.R
import app.namaztakip.alarm.launchAsync
import app.namaztakip.content.EsmaulHusna
import app.namaztakip.content.Mosques
import app.namaztakip.data.DailyContent
import app.namaztakip.data.DailyKind
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.ui.MainActivity
import app.namaztakip.ui.computeStats
import java.time.LocalDate

class EsmaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { ContentWidgets.updateAll(context) }
    }
}

class DailyWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { ContentWidgets.updateAll(context) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_NEXT) {
            val prefs = context.getSharedPreferences("widgets", Context.MODE_PRIVATE)
            prefs.edit().putInt("daily_kind", prefs.getInt("daily_kind", 0) + 1).apply()
            launchAsync { ContentWidgets.updateAll(context) }
        } else super.onReceive(context, intent)
    }

    companion object { const val ACTION_NEXT = "app.namaztakip.DAILY_NEXT" }
}

class TrackWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { ContentWidgets.updateAll(context) }
    }
}

class MosqueWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        launchAsync { ContentWidgets.updateAll(context) }
    }
}

/** Esmâ, günün metni, takip ve cami widget'ları. Gün değişiminde ve uygulama açılışında tazelenir. */
object ContentWidgets {
    private fun ids(context: Context, m: AppWidgetManager, c: Class<*>) = m.getAppWidgetIds(ComponentName(context, c))

    private fun open(context: Context, code: Int, tab: String, section: String? = null) = PendingIntent.getActivity(
        context, code,
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra("tab", tab)
            .apply { section?.let { putExtra("section", it) } },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    suspend fun updateAll(context: Context) {
        val m = AppWidgetManager.getInstance(context)
        val esma = ids(context, m, EsmaWidget::class.java)
        val daily = ids(context, m, DailyWidget::class.java)
        val track = ids(context, m, TrackWidget::class.java)
        val mosque = ids(context, m, MosqueWidget::class.java)
        if (esma.isNotEmpty()) m.updateAppWidget(esma, buildEsma(context))
        if (daily.isNotEmpty()) m.updateAppWidget(daily, buildDaily(context))
        if (track.isNotEmpty()) m.updateAppWidget(track, buildTrack(context))
        if (mosque.isNotEmpty()) m.updateAppWidget(mosque, buildMosque(context))
    }

    private fun buildEsma(context: Context): RemoteViews {
        val e = EsmaulHusna.forDate()
        return RemoteViews(context.packageName, R.layout.widget_esma).apply {
            setTextViewText(R.id.w_label, "Günün ismi · ${e.no}/99")
            setTextViewText(R.id.w_arabic, e.arabic)
            setTextViewText(R.id.w_name, e.name)
            setTextViewText(R.id.w_meaning, e.meaning)
            setOnClickPendingIntent(R.id.root, open(context, 21, "EXPLORE", "ESMA"))
        }
    }

    private fun buildDaily(context: Context): RemoteViews {
        val i = context.getSharedPreferences("widgets", Context.MODE_PRIVATE).getInt("daily_kind", 0)
        val kind = DailyKind.entries[Math.floorMod(i, DailyKind.entries.size)]
        val t = DailyContent.forDate(kind)
        return RemoteViews(context.packageName, R.layout.widget_daily).apply {
            setTextViewText(R.id.w_label, kind.title)
            setTextViewText(R.id.w_text, "“${t.text}”")
            setTextViewText(R.id.w_source, t.source)
            setOnClickPendingIntent(R.id.root, open(context, 22, "EXPLORE", "DAILY"))
            setOnClickPendingIntent(
                R.id.w_next,
                PendingIntent.getBroadcast(
                    context, 23,
                    Intent(context, DailyWidget::class.java).setAction(DailyWidget.ACTION_NEXT),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
        }
    }

    private suspend fun buildTrack(context: Context): RemoteViews {
        val repo = context.repo
        val today = LocalDate.now()
        val history = mutableMapOf<String, Set<Vakit>>()
        for (d in 0L..60L) {
            val date = today.minusDays(d).toString()
            val set = repo.prayedOn(date)
            if (set.isNotEmpty()) history[date] = set
        }
        val stats = computeStats(history, today)
        val prayed = history[today.toString()] ?: emptySet()
        val cells = listOf(
            Vakit.IMSAK to R.id.t_imsak, Vakit.OGLE to R.id.t_ogle, Vakit.IKINDI to R.id.t_ikindi,
            Vakit.AKSAM to R.id.t_aksam, Vakit.YATSI to R.id.t_yatsi,
        )
        return RemoteViews(context.packageName, R.layout.widget_track).apply {
            setTextViewText(R.id.w_count, "${Vakit.prayers.count { it in prayed }}/5")
            setTextViewText(R.id.w_streak, "🔥 ${stats.streak} gün seri")
            for ((v, id) in cells) {
                val done = v in prayed
                setTextViewText(id, (if (done) "✓\n" else "○\n") + v.prayerLabel)
                setInt(id, "setBackgroundResource", if (done) R.drawable.widget_pill else R.drawable.widget_cell)
            }
            setOnClickPendingIntent(R.id.root, open(context, 24, "TRACK"))
        }
    }

    private fun buildMosque(context: Context): RemoteViews {
        val m = Mosques.forDate()
        val views = RemoteViews(context.packageName, R.layout.widget_mosque)
        views.setTextViewText(R.id.w_name, m.name)
        views.setTextViewText(R.id.w_place, "${m.city}, ${m.country}")
        loadAsset(context, Mosques.asset(m))?.let { views.setImageViewBitmap(R.id.w_photo, it) }
        views.setOnClickPendingIntent(R.id.root, open(context, 25, "EXPLORE", "MOSQUE"))
        return views
    }

    private fun loadAsset(context: Context, path: String): Bitmap? = runCatching {
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()
}
