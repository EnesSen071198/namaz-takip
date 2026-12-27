package app.namaztakip.ui

import androidx.compose.ui.graphics.Color
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.namaztakip.content.Fikih
import app.namaztakip.content.Nafile
import app.namaztakip.data.DailyContent
import app.namaztakip.data.DailyKind
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val hm = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun Grid2(content: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

private val nafileEmoji = listOf("🌄", "☀️", "🌇", "🌙", "✨", "🕯️")

@Composable
fun NafileScreen(vm: MainViewModel) {
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
    var open by rememberSaveable { mutableIntStateOf(-1) }
    val today = days.firstOrNull { it.date == LocalDate.now().toString() }
    if (today == null) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val tomorrow = days.firstOrNull { it.date > today.date }
    val times = Nafile.times(today, tomorrow)
    val kerahat = Nafile.kerahat(today)
    Grid2 {
        items(times.size) { i ->
            val t = times[i]
            val active = !now.isBefore(t.start) && now.isBefore(t.end)
            GridTile(
                title = t.name,
                subtitle = "${t.start.format(hm)} – ${t.end.format(hm)}\n${t.rekat}",
                colors = TilePalette.of(i + 1),
                height = 150.dp,
                badge = if (active) "Şu an" else null,
                highlighted = active,
                top = { TileEmoji(nafileEmoji[i % nafileEmoji.size]) },
            ) { open = i }
        }
        item(span = { GridItemSpan(2) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kerahat vakitleri (namaz kılınmaz)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    kerahat.forEach { k ->
                        val active = !now.isBefore(k.start) && now.isBefore(k.end)
                        Row {
                            Text((if (active) "● " else "") + k.name, modifier = Modifier.weight(1f))
                            Text("${k.start.format(hm)} – ${k.end.format(hm)}", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        "Saatler Diyanet vakitlerinden yaklaşık olarak hesaplanır. O günün ikindisi kılınmadıysa güneş batarken bile kılınabilir.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    times.getOrNull(open)?.let { t ->
        DetailSheet(t.name, onDismiss = { open = -1 }) {
            Text("${t.start.format(hm)} – ${t.end.format(hm)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(t.rekat, style = MaterialTheme.typography.labelLarge)
            Text(t.info, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private val dailyEmoji = mapOf(DailyKind.AYET to "📖", DailyKind.HADIS to "🕋", DailyKind.DUA to "🤲")

@Composable
fun DailyScreen() {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf<DailyKind?>(null) }
    Grid2 {
        items(DailyKind.entries.size, span = { i -> GridItemSpan(if (i == 0) 2 else 1) }) { i ->
            val kind = DailyKind.entries[i]
            val item = DailyContent.forDate(kind)
            GridTile(
                title = kind.title,
                subtitle = "“${item.text}”",
                colors = TilePalette.of(i + 1),
                height = 170.dp,
                badge = item.source.substringBefore(",").take(18),
                top = { TileEmoji(dailyEmoji[kind] ?: "📖") },
            ) { open = kind }
        }
        item(span = { GridItemSpan(2) }) {
            Text(
                "Metinler her gün değişir. Ayet ve dua mealleri Diyanet İşleri Başkanlığı meali esas alınarak verilmiştir.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
    open?.let { kind ->
        val item = DailyContent.forDate(kind)
        DetailSheet(kind.title, onDismiss = { open = null }) {
            Text("“${item.text}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
            Text(item.source, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, "${item.text}\n(${item.source})\n\nSalahly")
                    context.startActivity(Intent.createChooser(send, "Paylaş"))
                }) { Icon(Icons.Default.Share, contentDescription = "Paylaş") }
            }
        }
    }
}

@Composable
fun FikihScreen(sections: List<app.namaztakip.content.FikihSection> = Fikih.sections, note: String = "Hanefî mezhebine göre özet bilgidir. Kaynak: Diyanet İşleri Başkanlığı İlmihali. Ayrıntı için din görevlisine danışabilirsiniz.", tileSub: (app.namaztakip.content.FikihSection) -> String = { "${it.items.size} başlık" }, header: (@Composable () -> Unit)? = null) {
    var open by rememberSaveable { mutableIntStateOf(PendingOpen.take(sections)) }
    Grid2 {
        if (header != null) item(span = { GridItemSpan(2) }) { header() }
        items(sections.size) { i ->
            val s = sections[i]
            GridTile(
                title = s.title,
                subtitle = tileSub(s),
                colors = TilePalette.of(i),
                top = { TileEmoji(s.emoji) },
            ) { open = i }
        }
        item(span = { GridItemSpan(2) }) {
            Text(
                note,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
    sections.getOrNull(open)?.let { s ->
        val pal = TilePalette.of(open)
        val accent = androidx.compose.ui.graphics.lerp(pal[0], Color.White, if (app.namaztakip.ui.theme.isAppDark()) 0.35f else 0f)
        DetailSheet("${s.emoji}  ${s.title}", onDismiss = { open = -1 }, colors = pal, subtitle = "${s.items.size} başlık") {
            InfoIntro(s.intro, accent)
            s.items.forEachIndexed { j, (title, body) -> InfoItemCard(j + 1, title, body, accent) }
        }
    }
}

@Suppress("unused")
private fun ZonedDateTime.hm() = format(hm)


/** Ana sayfadan bir başlığa dokununca, bölüm açılır açılmaz o başlığın ayrıntısı gösterilir. */
object PendingOpen {
    var title: String? = null
    fun take(sections: List<app.namaztakip.content.FikihSection>): Int {
        val t = title ?: return -1
        title = null
        return sections.indexOfFirst { it.title == t }
    }
}
