package app.namaztakip.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.Nafile
import app.namaztakip.content.QuizBank
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Vakit
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Ana sayfadaki kısayollar. Kullanıcı ekler, çıkarır, sıralar. */
enum class Shortcut(val emoji: String, val label: String, val tab: Tab, val section: ExploreSection?, val colors: List<Long>) {
    ZIKIR("📿", "Zikirmatik", Tab.EXPLORE, ExploreSection.ZIKIR, listOf(0xFF0E7C86, 0xFF07434A)),
    QIBLA("🧭", "Kıble", Tab.QIBLA, null, listOf(0xFF2E5E8C, 0xFF16304A)),
    MOSQUE("🕌", "Camiler", Tab.EXPLORE, ExploreSection.MOSQUE, listOf(0xFF7A3E6E, 0xFF3B1C35)),
    NAFILE("🌅", "Nafile", Tab.EXPLORE, ExploreSection.NAFILE, listOf(0xFFB8860B, 0xFF6B4A0B)),
    QUIZ("🏆", "Yarışma", Tab.EXPLORE, ExploreSection.QUIZ, listOf(0xFFC0563A, 0xFF6B2A18)),
    FIKIH("🧎", "Rehber", Tab.EXPLORE, ExploreSection.FIKIH, listOf(0xFF3F6E3A, 0xFF1D3A1A)),
    ESMA("✨", "Esmâ", Tab.EXPLORE, ExploreSection.ESMA, listOf(0xFF1B6B4F, 0xFF0B2E22)),
    DAILY("📖", "Ayet ve Dua", Tab.EXPLORE, ExploreSection.DAILY, listOf(0xFF2E5E8C, 0xFF16304A)),
    DUALAR("🤲", "Dualar", Tab.EXPLORE, ExploreSection.DUALAR, listOf(0xFF2E5E8C, 0xFF16304A)),
    GUNLER("📅", "Dinî Günler", Tab.EXPLORE, ExploreSection.GUNLER, listOf(0xFF5B4BA8, 0xFF2A2160)),
    PEYGAMBER("🌟", "Peygamberler", Tab.EXPLORE, ExploreSection.PEYGAMBER, listOf(0xFFB8860B, 0xFF6B4A0B)),
    HADIS("📜", "Kırk Hadis", Tab.EXPLORE, ExploreSection.HADIS, listOf(0xFF7A3E6E, 0xFF3B1C35)),
    TRACK("✅", "Takip", Tab.TRACK, null, listOf(0xFF5B4BA8, 0xFF2A2160)),
    SETTINGS("⏰", "Alarmlar", Tab.SETTINGS, null, listOf(0xFF4A5568, 0xFF1F2733)),
    RADYO("📻", "Radyo", Tab.EXPLORE, ExploreSection.RADYO, listOf(0xFF0F5C45, 0xFF083A2C)),
    COCUK("🧸", "Çocuk", Tab.EXPLORE, ExploreSection.COCUK, listOf(0xFFFF8C61, 0xFFC2416B)),
    DUVAR("🖼️", "Duvar kâğıdı", Tab.EXPLORE, ExploreSection.DUVAR, listOf(0xFF23408E, 0xFF0A1A44)),
    KERAHAT("⛔", "Kerahat", Tab.EXPLORE, ExploreSection.KERAHAT, listOf(0xFFB3412F, 0xFF6B1F14)),
    ZEKAT("💰", "Zekât", Tab.EXPLORE, ExploreSection.ZEKAT, listOf(0xFF2E7D4F, 0xFF123A24)),
    KURAN("📖", "Kur'an", Tab.QURAN, null, listOf(0xFFC08A1E, 0xFF6B4A0B)),
    ;

    /** Kısayolun altında görünen kısa canlı bilgi. */
    fun hint(): String = when (this) {
        GUNLER -> app.namaztakip.content.DiniGunler.next()?.let { g ->
            val d = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), g.date)
            if (d <= 0) "Bugün" else "$d gün"
        } ?: ""
        ESMA -> app.namaztakip.content.EsmaulHusna.forDate().name
        RADYO -> "Canlı"
        QIBLA -> "Pusula"
        ZIKIR -> "Tesbihat"
        QUIZ -> "Oyna"
        COCUK -> "Oyunlar"
        KERAHAT -> "Vakitler"
        KURAN -> "Sureler"
        DUALAR -> "Arapça, meal"
        MOSQUE -> "Fotoğraflı"
        DUVAR -> "Kâbe, ayet"
        ZEKAT -> "Hesapla"
        TRACK -> "Bugün"
        SETTINGS -> "Bildirim"
        NAFILE -> "Vakitler"
        FIKIH -> "Namaz"
        DAILY -> "Günün"
        PEYGAMBER -> "25 peygamber"
        HADIS -> "Hadisler"
        else -> ""
    }

    companion object {
        val default = listOf(ZIKIR, RADYO, GUNLER, KURAN, COCUK, QUIZ, ESMA, DUALAR)
    }
}

private object ShortcutStore {
    private const val KEY = "shortcuts"
    fun load(context: Context): List<Shortcut> {
        val prefs = context.getSharedPreferences("ui", Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null) ?: return Shortcut.default
        var list = raw.split(',').filter { it.isNotBlank() }.mapNotNull { n -> Shortcut.entries.firstOrNull { it.name == n } }
        // Zikirmatik sonradan geldi: mevcut kullanıcılara bir kez başa ekle.
        if (!prefs.getBoolean("zikir_added", false)) {
            if (Shortcut.ZIKIR !in list) list = listOf(Shortcut.ZIKIR) + list
            prefs.edit().putBoolean("zikir_added", true).putString(KEY, list.joinToString(",") { it.name }).apply()
        }
        // 1.5.0: yeni kısayolları (radyo, çocuk, mübarek günler, Kur'an) mevcut kullanıcılara bir kez ekle.
        if (!prefs.getBoolean("v15_added", false)) {
            val add = listOf(Shortcut.RADYO, Shortcut.COCUK, Shortcut.GUNLER, Shortcut.KURAN).filter { it !in list }
            list = (list.take(4) + add + list.drop(4))
            prefs.edit().putBoolean("v15_added", true).putString(KEY, list.joinToString(",") { it.name }).apply()
        }
        return list
    }
    fun save(context: Context, list: List<Shortcut>) {
        context.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putString(KEY, list.joinToString(",") { it.name }).apply()
    }
}

@Composable
fun ShortcutsRow(onNavigate: (Tab, ExploreSection?) -> Unit) {
    val context = LocalContext.current
    var list by remember { mutableStateOf(ShortcutStore.load(context)) }
    var editing by rememberSaveable { mutableStateOf(false) }
    fun update(l: List<Shortcut>) { list = l; ShortcutStore.save(context, l) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Kısayollar", trailing = "Düzenle", onTrailing = { editing = true })
        val tiles = list.take(8)
        tiles.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { s ->
                    ShortcutTile(s.emoji, s.label, Brush.linearGradient(s.colors.map { Color(it) }), hint = s.hint(), modifier = Modifier.weight(1f)) { onNavigate(s.tab, s.section) }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (list.size > 8) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list.drop(8), key = { it.name }) { s ->
                    ShortcutTile(s.emoji, s.label, Brush.linearGradient(s.colors.map { Color(it) }), hint = s.hint(), modifier = Modifier.width(84.dp)) { onNavigate(s.tab, s.section) }
                }
            }
        }
        if (list.isEmpty()) {
            ShortcutTile("✏️", "Kısayol ekle", Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.surfaceContainerHigh)), dark = true, modifier = Modifier.fillMaxWidth()) { editing = true }
        }
    }

    if (editing) {
        DetailSheet("Kısayolları düzenle", onDismiss = { editing = false }) {
            Text("Sırayı oklarla değiştir, istemediğini çıkar, alttan yenisini ekle.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Ana sayfada (${list.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (list.isEmpty()) Text("Hiç kısayol yok. Aşağıdan ekleyebilirsin.", style = MaterialTheme.typography.bodySmall)
            list.forEachIndexed { i, s ->
                EditRow(s) {
                    IconButton(enabled = i > 0, onClick = { update(list.toMutableList().apply { add(i - 1, removeAt(i)) }) }) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Yukarı")
                    }
                    IconButton(enabled = i < list.lastIndex, onClick = { update(list.toMutableList().apply { add(i + 1, removeAt(i)) }) }) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Aşağı")
                    }
                    IconButton(onClick = { update(list - s) }) {
                        Icon(Icons.Default.Close, contentDescription = "Çıkar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            val rest = Shortcut.entries.filter { it !in list }
            if (rest.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("Eklenebilir", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                rest.forEach { s ->
                    EditRow(s) {
                        IconButton(onClick = { update(list + s) }) {
                            Icon(Icons.Default.Add, contentDescription = "Ekle", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            TextButton(onClick = { update(Shortcut.default) }) { Text("Varsayılana dön") }
        }
    }
}

@Composable
private fun EditRow(s: Shortcut, actions: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(s.colors.map { Color(it) })),
            contentAlignment = Alignment.Center,
        ) { Text(s.emoji, fontSize = 18.sp) }
        Spacer(Modifier.width(12.dp))
        Text(s.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
private fun ShortcutTile(emoji: String, label: String, brush: Brush, dark: Boolean = false, hint: String = "", modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(brush).clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 26.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            color = if (dark) MaterialTheme.colorScheme.onSurface else Color.White,
        )
        if (hint.isNotEmpty()) Text(
            hint, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            color = if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.78f),
        )
    }
}

private val hm = DateTimeFormatter.ofPattern("HH:mm")

/** Şu an hangi nafile veya kerahat vaktindeyiz; değilse sıradaki nafile. */
@Composable
fun NowCard(today: PrayerDay, tomorrow: PrayerDay?, now: ZonedDateTime, onClick: () -> Unit) {
    val kerahat = remember(today) { Nafile.kerahat(today) }
    val nafile = remember(today, tomorrow) { Nafile.times(today, tomorrow) }
    val k = kerahat.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val active = nafile.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val upcoming = nafile.filter { it.start.isAfter(now) }.minByOrNull { it.start }
    val (emoji, title, sub, colors) = when {
        k != null -> listOf("⛔", "Kerahat vakti: ${k.name}", "${k.end.format(hm)}'e kadar namaz kılınmaz", "err")
        active != null -> listOf("🌿", "Şu an ${active.name} vakti", "${active.start.format(hm)} – ${active.end.format(hm)} · ${active.rekat}", "ok")
        upcoming != null -> listOf("🕰️", "Sıradaki: ${upcoming.name}", "${upcoming.start.format(hm)}'de başlar · ${upcoming.rekat}", "next")
        else -> return
    }
    val brush = when (colors) {
        "err" -> listOf(Color(0xFFB3412F), Color(0xFF6B1F14))
        "ok" -> listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22))
        else -> listOf(Color(0xFFB8860B), Color(0xFF6B4A0B))
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(brush)).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 30.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = Color.White, fontSize = 26.sp)
    }
}

/** Son 7 günün kılınan vakit sayısı, mini sütunlar. */
@Composable
fun WeekCard(history: Map<String, Set<Vakit>>, streak: Int, onClick: () -> Unit) {
    val today = LocalDate.now()
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val tr = Locale.forLanguageTag("tr-TR")
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.clickable(onClick = onClick)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Bu hafta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    "$streak gün seri", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x33F2C45A)).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                days.forEach { d ->
                    val n = history[d.toString()]?.count { it.isPrayer } ?: 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.width(26.dp).height(64.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.BottomCenter) {
                            if (n > 0) Box(
                                Modifier.fillMaxWidth().height((64 * n / 5).dp).clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(if (n == 5) listOf(Color(0xFFF2C45A), Color(0xFFB8860B)) else listOf(Color(0xFF3FBF8A), Color(0xFF1B6B4F)))),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            d.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, tr).take(3),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                            color = if (d == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Her gün bir soru; cevap o gün için hatırlanır. */
@Composable
fun DailyQuestionCard(onMore: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quiz", Context.MODE_PRIVATE) }
    val today = LocalDate.now()
    val q = remember { QuizBank.all[Math.floorMod(today.toEpochDay() * 7 + 3, QuizBank.all.size.toLong()).toInt()] }
    val key = "daily_$today"
    var picked by remember { mutableStateOf(prefs.getInt(key, -1).takeIf { it >= 0 }) }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF5B4BA8), Color(0xFF2A2160)))).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("🧠 Günün sorusu · ${q.category.label}", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
        Text(q.text, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        q.options.forEachIndexed { i, o ->
            val p = picked
            val bg = when {
                p == null -> Color.White.copy(alpha = 0.12f)
                i == q.answer -> Color(0xFF3FBF8A)
                i == p -> Color(0xFFD9534F)
                else -> Color.White.copy(alpha = 0.06f)
            }
            Text(
                o, color = Color.White, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                    .clickable(enabled = p == null) { picked = i; prefs.edit().putInt(key, i).apply() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        picked?.let { p ->
            Text(
                (if (p == q.answer) "Doğru! " else "Doğru cevap: ${q.options[q.answer]}. ") + q.note,
                color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(
            "Yarışmaya git ›", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().clickable(onClick = onMore),
        )
    }
}


/** İki renkli yarım kart: Kıble ve sıradaki mübarek gün. */
@Composable
fun QiblaAndDayRow(onQibla: () -> Unit, onDays: () -> Unit) {
    val next = remember { app.namaztakip.content.DiniGunler.next() }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MiniCard(
            emoji = "🧭", title = "Kıble", sub = "Pusulayı aç, Kâbe yönünü bul",
            colors = listOf(Color(0xFF2E5E8C), Color(0xFF16304A)), modifier = Modifier.weight(1f), onClick = onQibla,
        )
        val sub = next?.let {
            val left = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), it.date)
            if (left <= 0) "Bugün · ${it.name}" else "${it.name} · $left gün"
        } ?: "Dinî günler takvimi"
        MiniCard(
            emoji = next?.emoji ?: "📅", title = "Mübarek gün", sub = sub,
            colors = listOf(Color(0xFF5B4BA8), Color(0xFF2A2160)), modifier = Modifier.weight(1f), onClick = onDays,
        )
    }
}

@Composable
private fun MiniCard(emoji: String, title: String, sub: String, colors: List<Color>, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(128.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(colors)).clickable(onClick = onClick).padding(16.dp),
    ) {
        Text(emoji, fontSize = 30.sp, modifier = Modifier.align(Alignment.TopStart))
        Text("›", color = Color.White.copy(alpha = 0.7f), fontSize = 22.sp, modifier = Modifier.align(Alignment.TopEnd))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 2)
        }
    }
}

/** Günün suresi: Kur'an sekmesine götürür. */
@Composable
fun SureOfDayCard(onClick: () -> Unit) {
    val list = app.namaztakip.content.Sureler.list
    val s = remember { list[Math.floorMod(LocalDate.now().toEpochDay(), list.size.toLong()).toInt()] }
    val accent = app.namaztakip.ui.theme.LocalAccent.current
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Color(0xFFC08A1E), Color(0xFF6B4A0B)))),
                contentAlignment = Alignment.Center,
            ) { Text("${s.no}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Günün suresi", style = MaterialTheme.typography.labelLarge, color = accent)
                Text("${s.name} Sûresi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${s.meaning} · ${s.okunus.size} ayet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("▶ Dinle", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
}

/** Namaz sonrası tesbihat kısayolu. */
@Composable
fun TesbihatCard(onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0E7C86), Color(0xFF07434A)))).clickable(onClick = onClick).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Namaz sonrası tesbihat", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Sübhânallah · Elhamdülillah · Allâhu ekber (33'er)", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
            }
            Text("📿", fontSize = 34.sp)
        }
    }
}
