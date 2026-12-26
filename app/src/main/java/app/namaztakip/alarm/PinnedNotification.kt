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
import app.namaztakip.ui.AppActivity
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Bildirim çubuğunda sabit duran vakit bildirimi (varsayılan açık).
 * Kapalı hâlde: sıradaki vakit + canlı geri sayım. Açık hâlde: günün 6 vakti, kılınanlar ✓.
 * Geri sayım sistemin Chronometer bileşeniyle akar, sürekli güncelleme gerektirmez.
 */
/** Sabit bildirimin görünüm ayarları (Ayarlar > Bildirim görünümü). */
object NotifStyle {
    private fun p(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE)
    val accents = listOf(
        "Altın" to 0xFFB8872A.toInt(), "Zümrüt" to 0xFF1F8A5B.toInt(), "Mavi" to 0xFF2F7BD0.toInt(),
        "Mor" to 0xFF7B5CC4.toInt(), "Gül" to 0xFFC2416B.toInt(), "Turkuaz" to 0xFF0E9AA7.toInt(),
    )
    fun countdown(c: Context) = p(c).getBoolean("pn_countdown", true)
    fun place(c: Context) = p(c).getBoolean("pn_place", true)
    fun count(c: Context) = p(c).getBoolean("pn_count", true)
    fun expand(c: Context) = p(c).getBoolean("pn_expand", true)
    fun button(c: Context) = p(c).getBoolean("pn_button", true)
    fun showGunes(c: Context) = p(c).getBoolean("pn_gunes", true)
    fun bigText(c: Context) = p(c).getBoolean("pn_big", false)
    /** Arka plan: 0 = sistem (telefonun kendi rengi). */
    val backgrounds = listOf(
        Triple("Sistem", 0, listOf(0xFF2B2F2C, 0xFF2B2F2C)),
        Triple("Gece", R.drawable.notif_bg_gece, listOf(0xFF0A1230, 0xFF24408A)),
        Triple("Zümrüt", R.drawable.notif_bg_zumrut, listOf(0xFF06281E, 0xFF1F7A57)),
        Triple("Şafak", R.drawable.notif_bg_safak, listOf(0xFF1B1446, 0xFFB0567A)),
        Triple("Kâbe", R.drawable.notif_bg_kabe, listOf(0xFF000000, 0xFF3A2E14)),
        Triple("Toprak", R.drawable.notif_bg_kahve, listOf(0xFF2A1A0C, 0xFF7A4A22)),
    )
    fun bg(c: Context) = p(c).getInt("pn_bg", 0).coerceIn(0, backgrounds.size - 1)
    fun setBg(c: Context, i: Int) = p(c).edit().putInt("pn_bg", i).apply()
    fun accent(c: Context) = p(c).getInt("pn_accent", 0).coerceIn(0, accents.size - 1)
    fun accentColor(c: Context) = accents[accent(c)].second
    fun set(c: Context, key: String, v: Boolean) = p(c).edit().putBoolean(key, v).apply()
    fun setAccent(c: Context, i: Int) = p(c).edit().putInt("pn_accent", i).apply()
}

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

        val accent = NotifStyle.accentColor(context)
        val showCountdown = NotifStyle.countdown(context)
        fun header(v: RemoteViews) {
            v.setTextViewText(R.id.n_next, nextLabel)
            if (showCountdown) {
                v.setChronometer(R.id.n_countdown, SystemClock.elapsedRealtime() + remaining, null, true)
                v.setChronometerCountDown(R.id.n_countdown, true)
                v.setTextViewTextSize(R.id.n_countdown, android.util.TypedValue.COMPLEX_UNIT_SP, if (NotifStyle.bigText(context)) 30f else 22f)
            } else {
                v.setViewVisibility(R.id.n_countdown, android.view.View.GONE)
                v.setTextViewTextSize(R.id.n_next, android.util.TypedValue.COMPLEX_UNIT_SP, if (NotifStyle.bigText(context)) 20f else 16f)
            }
            v.setTextViewText(R.id.n_place, settings.placeLabel)
            v.setTextViewText(R.id.n_count, countText)
            v.setTextColor(R.id.n_count, accent)
            val bgRes = NotifStyle.backgrounds[NotifStyle.bg(context)].second
            if (bgRes != 0) {
                v.setInt(R.id.n_root, "setBackgroundResource", bgRes)
                val pad = (12 * context.resources.displayMetrics.density).toInt()
                v.setViewPadding(R.id.n_root, pad, pad, pad, pad)
                val white = 0xFFFFFFFF.toInt()
                listOf(R.id.n_next, R.id.n_countdown, R.id.n_place).forEach { v.setTextColor(it, white) }
            }
            if (!NotifStyle.place(context)) v.setViewVisibility(R.id.n_place, android.view.View.GONE)
            if (!NotifStyle.count(context)) v.setViewVisibility(R.id.n_count, android.view.View.GONE)
        }

        val small = RemoteViews(context.packageName, R.layout.notif_pinned).also(::header)
        val big = RemoteViews(context.packageName, R.layout.notif_pinned_big).also(::header)
        fillTimes(context, big, today, next.vakit.takeIf { next.day.date == today.date }, prayed)
        if (NotifStyle.backgrounds[NotifStyle.bg(context)].second != 0) {
            val white = 0xFFFFFFFF.toInt()
            val nextV = next.vakit.takeIf { next.day.date == today.date }
            cells.forEach { (v, ids) -> if (v != nextV) { big.setTextColor(ids.first, white); big.setTextColor(ids.second, white) } }
        }
        if (!NotifStyle.showGunes(context)) big.setViewVisibility(R.id.n_cell_gunes, android.view.View.GONE)

        val builder = NotificationCompat.Builder(context, NamazApp.CHANNEL_PIN)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(nextLabel)
            .setContentText("${settings.placeLabel} · Bugün $count/5")
            .setCustomContentView(small)
            .setCustomBigContentView(if (NotifStyle.expand(context)) big else small)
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
            .setColor(accent)
            .setContentIntent(
                PendingIntent.getActivity(context, 2, Intent(context, AppActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            )

        // İçinde bulunulan vakit henüz işaretlenmediyse "Kıldım" butonu
        val current = Repository.currentVakit(today)
        if (NotifStyle.button(context) && today.date == todayStr && current != null && current.isPrayer && current !in prayed) {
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
        val accent = NotifStyle.accentColor(context)
        val now = ZonedDateTime.now()
        for ((vakit, ids) in cells) {
            v.setTextViewText(ids.second, day.timeText(vakit))
            v.setTextColor(ids.third, accent)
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
