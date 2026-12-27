package app.namaztakip.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.DiniGunler
import app.namaztakip.content.Hadisler
import app.namaztakip.content.NamazDualari
import app.namaztakip.content.Peygamberler
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
private fun Grid(content: LazyGridScope.() -> Unit) = LazyVerticalGrid(
    columns = GridCells.Fixed(2),
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    content = content,
)

@Composable
private fun ShareButton(text: String) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth()) {
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "$text\n\nSalahly")
            context.startActivity(Intent.createChooser(send, "Paylaş"))
        }) { Icon(Icons.Default.Share, contentDescription = "Paylaş") }
    }
}

@Composable
fun DualarScreen() {
    val all = remember { NamazDualari.list + app.namaztakip.content.GunlukDualar.list }
    var open by rememberSaveable {
        mutableIntStateOf(PendingOpen.title?.let { t -> all.indexOfFirst { it.title == t }.also { if (it >= 0) PendingOpen.title = null } } ?: -1)
    }
    val n1 = NamazDualari.list.size
    var yasin by rememberSaveable { mutableStateOf(false) }
    if (yasin) {
        androidx.activity.compose.BackHandler { yasin = false }
        YasinReader { yasin = false }
        return
    }
    Grid {
        item(span = { GridItemSpan(2) }) { YasinCard { yasin = true } }
        item(span = { GridItemSpan(2) }) { GroupHeader("🕌", "Namazda okunanlar (${n1})", MaterialTheme.colorScheme.primary) }
        items(n1) { i ->
            val d = all[i]
            GridTile(d.title, d.where, TilePalette.of(i), height = 150.dp, top = { TileEmoji(d.emoji) }) { open = i }
        }
        item(span = { GridItemSpan(2) }) { GroupHeader("🤲", "Günlük dualar (${all.size - n1})", MaterialTheme.colorScheme.primary) }
        items(all.size - n1) { k ->
            val i = n1 + k
            val d = all[i]
            GridTile(d.title, d.where, TilePalette.of(i), height = 150.dp, top = { TileEmoji(d.emoji) }) { open = i }
        }
    }
    all.getOrNull(open)?.let { d -> DuaSheet(d) { open = -1 } }
}

@Composable
fun PeygamberScreen() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    Grid {
        item(span = { GridItemSpan(2) }) {
            Text("Kur'an-ı Kerim'de adı geçen 25 peygamber", style = MaterialTheme.typography.bodyLarge)
        }
        items(Peygamberler.list.size) { i ->
            val p = Peygamberler.list[i]
            GridTile(p.name, p.info, TilePalette.of(i), height = 140.dp, badge = p.no.toString()) { open = i }
        }
    }
    Peygamberler.list.getOrNull(open)?.let { p ->
        DetailSheet(p.name, onDismiss = { open = -1 }) {
            Text("${p.no}. peygamber", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(p.info, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            app.namaztakip.content.PeygamberDetay.map[p.name]?.let { Text(it, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp) }
            ShareButton("${p.name}\n\n" + (app.namaztakip.content.PeygamberDetay.map[p.name] ?: p.info))
        }
    }
}

@Composable
fun HadisScreen() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    Grid {
        items(Hadisler.list.size) { i ->
            val h = Hadisler.list[i]
            GridTile("“${h.text}”", h.source, TilePalette.of(i + 3), height = 170.dp, badge = "${i + 1}") { open = i }
        }
    }
    Hadisler.list.getOrNull(open)?.let { h ->
        DetailSheet("Hadis-i Şerif", onDismiss = { open = -1 }) {
            Text("“${h.text}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
            Text(h.source, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            app.namaztakip.content.HadisAciklama.list.getOrNull(open)?.let {
                Text("Açıklama", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(it, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
            }
            ShareButton("${h.text}\n(${h.source})")
        }
    }
}

@Composable
fun GunlerScreen(asTab: Boolean = false) {
    val today = LocalDate.now()
    val next = DiniGunler.next(today)
    val fmt = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"))
    val context = LocalContext.current
    var open by rememberSaveable { mutableIntStateOf(-1) }
    fun addToCalendar(g: app.namaztakip.content.DiniGun) {
        val zone = java.time.ZoneId.systemDefault()
        val start = g.date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = g.date.plusDays(g.days.toLong()).atStartOfDay(zone).toInstant().toEpochMilli()
        val i = Intent(Intent.ACTION_INSERT).setData(android.provider.CalendarContract.Events.CONTENT_URI)
            .putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
            .putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, end)
            .putExtra(android.provider.CalendarContract.EXTRA_EVENT_ALL_DAY, true)
            .putExtra(android.provider.CalendarContract.Events.TITLE, "${g.emoji} ${g.name}")
            .putExtra(android.provider.CalendarContract.Events.DESCRIPTION, g.info + "\n\nSalahly")
        runCatching { context.startActivity(i) }.onFailure {
            android.widget.Toast.makeText(context, "Takvim uygulaması bulunamadı", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    Grid {
        if (asTab) item(span = { GridItemSpan(2) }) { ScreenTitle("Mübarek Günler", subtitle = "Kandiller, bayramlar ve önemli günler", emoji = "🌙") }
        next?.let { g ->
            item(span = { GridItemSpan(2) }) {
                val left = ChronoUnit.DAYS.between(today, g.date)
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF5B4BA8), Color(0xFF2A2160))))
                        .clickable { open = DiniGunler.list.indexOf(g) }.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Sıradaki", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                    Text("${g.emoji}  ${g.name}", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(g.date.format(fmt), color = Color.White.copy(alpha = 0.85f))
                    Text(if (left <= 0) "Bugün" else "$left gün kaldı", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Light)
                    Text(g.info, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 3,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        androidx.compose.material3.FilledTonalButton(onClick = { addToCalendar(g) }) { Text("📅 Takvime ekle") }
                        WidgetPlusButton { app.namaztakip.widget.WidgetPin.requestGun(it, DiniGunler.list.indexOf(g)) }
                    }
                }
            }
        }
        items(DiniGunler.list.size) { i ->
            val g = DiniGunler.list[i]
            val past = g.date.plusDays(g.days - 1L).isBefore(today)
            GridTile(
                g.name,
                g.date.format(DateTimeFormatter.ofPattern("d MMMM EEEE", Locale.forLanguageTag("tr-TR"))) + if (g.days > 1) " · ${g.days} gün" else "",
                if (past) listOf(Color(0xFF8A8A8A), Color(0xFF4A4A4A)) else TilePalette.of(i),
                height = 130.dp,
                badge = if (g == next) "Sıradaki" else null,
                highlighted = g == next,
                top = { TileEmoji(g.emoji) },
            ) { open = i }
        }
        item(span = { GridItemSpan(2) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(4.dp))
                Text("Kaynak: Diyanet İşleri Başkanlığı 2027 dinî günler takvimi. Kandiller, belirtilen günü bağlayan gecedir.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    DiniGunler.list.getOrNull(open)?.let { g ->
        DetailSheet("${g.emoji}  ${g.name}", onDismiss = { open = -1 }) {
            val left = ChronoUnit.DAYS.between(today, g.date)
            Text(g.date.format(fmt) + if (g.days > 1) " · ${g.days} gün" else "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(when { left > 0 -> "$left gün kaldı"; left == 0L -> "Bugün"; else -> "Geçti" }, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(g.info, style = MaterialTheme.typography.bodyLarge)
            if (left >= 0) {
                androidx.compose.material3.Button(onClick = { addToCalendar(g) }, modifier = Modifier.fillMaxWidth()) { Text("📅 Takvime ekle") }
                androidx.compose.material3.OutlinedButton(onClick = { app.namaztakip.widget.WidgetPin.requestGun(context, open) }, modifier = Modifier.fillMaxWidth()) { Text("➕ Ana ekrana geri sayım widget'ı ekle") }
            }
            ShareButton("${g.emoji} ${g.name}\n${g.date.format(fmt)}\n\n${g.info}")
        }
    }
}

@Composable
fun DuaSheet(d: app.namaztakip.content.Dua, onDismiss: () -> Unit) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val ui = androidx.compose.runtime.remember { context.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE) }
        var size by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(ui.getInt("ar_size", 28)) }
        val k = size / 28f
        DetailSheet("${d.emoji}  ${d.title}", onDismiss = onDismiss) {
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(d.where, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                androidx.compose.material3.TextButton(onClick = { size = (size - 2).coerceAtLeast(20); ui.edit().putInt("ar_size", size).apply() }) { Text("A−") }
                androidx.compose.material3.TextButton(onClick = { size = (size + 2).coerceAtMost(48); ui.edit().putInt("ar_size", size).apply() }) { Text("A+", fontWeight = FontWeight.Bold) }
            }
            if (d.arabicText.isNotEmpty()) {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    Text(
                        d.arabicText, fontSize = (24 * k).sp, lineHeight = (44 * k).sp, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)).padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                    )
                }
            }
            if (d.arabicText.isNotEmpty()) {
                val speaker = rememberArabicSpeaker()
                var voices by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Button(onClick = { speaker.speakArabic(d.arabicText, d.okunus) }) { Text("▶ Arapça dinle") }
                    androidx.compose.material3.OutlinedButton(onClick = { voices = !voices }) { Text(if (voices) "Kapat" else "🎙 Ses seç") }
                }
                if (voices) ArabicVoicePicker()
            }
            Text("Okunuşu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(d.okunus, fontSize = (16 * k).sp, lineHeight = (26 * k).sp)
            Text("Anlamı", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(d.meal, fontSize = (15 * k).sp, lineHeight = (22 * k).sp, fontStyle = FontStyle.Italic)
            ShareButton("${d.title}\n\n${d.arabicText}\n\n${d.okunus}\n\n${d.meal}")
    }
}
