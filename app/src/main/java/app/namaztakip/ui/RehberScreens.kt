package app.namaztakip.ui

import android.content.Intent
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
import androidx.compose.runtime.mutableIntStateOf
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
    var open by rememberSaveable { mutableIntStateOf(-1) }
    Grid {
        items(NamazDualari.list.size) { i ->
            val d = NamazDualari.list[i]
            GridTile(d.title, d.where, TilePalette.of(i), height = 150.dp, top = { TileEmoji(d.emoji) }) { open = i }
        }
    }
    NamazDualari.list.getOrNull(open)?.let { d ->
        DetailSheet("${d.emoji}  ${d.title}", onDismiss = { open = -1 }) {
            Text(d.where, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (d.arabicText.isNotEmpty()) {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    Text(
                        d.arabicText, fontSize = 24.sp, lineHeight = 44.sp, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)).padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                    )
                }
            }
            Text("Okunuşu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(d.okunus, style = MaterialTheme.typography.bodyLarge, lineHeight = 26.sp)
            Text("Anlamı", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(d.meal, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
            ShareButton("${d.title}\n\n${d.arabicText}\n\n${d.okunus}\n\n${d.meal}")
        }
    }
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
            Text(p.info, style = MaterialTheme.typography.bodyLarge)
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
            ShareButton("${h.text}\n(${h.source})")
        }
    }
}

@Composable
fun GunlerScreen() {
    val today = LocalDate.now()
    val next = DiniGunler.next(today)
    val fmt = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"))
    Grid {
        next?.let { g ->
            item(span = { GridItemSpan(2) }) {
                val left = ChronoUnit.DAYS.between(today, g.date)
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF5B4BA8), Color(0xFF2A2160)))).padding(20.dp),
                ) {
                    Text("Sıradaki", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                    Text("${g.emoji}  ${g.name}", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(g.date.format(fmt), color = Color.White.copy(alpha = 0.85f))
                    Text(
                        if (left <= 0) "Bugün" else "$left gün kaldı",
                        color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Light,
                    )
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
            ) {}
        }
        item(span = { GridItemSpan(2) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(4.dp))
                Text("Kaynak: Diyanet İşleri Başkanlığı 2027 dinî günler takvimi. Kandiller, belirtilen günü bağlayan gecedir.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
