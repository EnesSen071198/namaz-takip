package app.namaztakip.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.data.Vakit
import app.namaztakip.ui.theme.LocalAccent
import java.time.LocalDate

/** Vakit vakit kılınma oranı: son 7 / 30 / 90 gün. En çok kaçırılan vakti öne çıkarır. */
@Composable
fun VakitBreakdownCard(history: Map<String, Set<Vakit>>) {
    val ranges = listOf(7, 30, 90)
    var range by rememberSaveable { mutableIntStateOf(30) }
    val today = LocalDate.now()
    val counts = remember(history, range) {
        val from = today.minusDays(range - 1L).toString()
        val sets = history.filterKeys { it >= from }.values
        Vakit.prayers.associateWith { v -> sets.count { v in it } }
    }
    val worst = counts.minByOrNull { it.value }
    val cs = MaterialTheme.colorScheme
    val accent = LocalAccent.current
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Vakit vakit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ranges.forEach { r ->
                    FilterChip(selected = r == range, onClick = { range = r }, label = { Text("$r gün") })
                }
            }
            Vakit.prayers.forEach { v ->
                val n = counts[v] ?: 0
                val f = n / range.toFloat()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(v.prayerLabel, Modifier.width(60.dp), style = MaterialTheme.typography.bodyMedium)
                    Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(cs.surfaceVariant)) {
                        if (f > 0f) Box(
                            Modifier.fillMaxWidth(f.coerceIn(0.03f, 1f)).height(14.dp).clip(RoundedCornerShape(7.dp))
                                .background(Brush.horizontalGradient(listOf(cs.primary, accent)))
                        )
                    }
                    Text("$n/$range", Modifier.width(56.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.labelMedium)
                }
            }
            if (worst != null && counts.values.any { it < range }) {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cs.tertiaryContainer).padding(12.dp)
                ) {
                    Text(
                        "En çok kaçırılan: ${worst.key.prayerLabel} (${range - worst.value} vakit). " +
                            "Bu vakit için bildirimi açık tutmak ve ezandan önce hatırlatma kurmak işini kolaylaştırır.",
                        style = MaterialTheme.typography.bodySmall, color = cs.onTertiaryContainer,
                    )
                }
            }
        }
    }
}

private data class Badge(val emoji: String, val title: String, val desc: String, val earned: Boolean)

/** Rozetler: seri, toplam vakit ve sabah namazı hedefleri. */
@Composable
fun BadgesCard(history: Map<String, Set<Vakit>>, stats: Stats) {
    val badges = remember(history, stats) {
        val total = history.values.sumOf { s -> s.count { it.isPrayer } }
        val sabah = history.values.count { Vakit.IMSAK in it }
        val fullDays = history.values.count { it.containsAll(Vakit.prayers) }
        listOf(
            Badge("🌱", "İlk adım", "İlk vakti işaretle", total >= 1),
            Badge("✅", "Tam gün", "Bir günde 5 vakit", fullDays >= 1),
            Badge("🔥", "7 gün seri", "7 gün aralıksız 5 vakit", stats.best >= 7),
            Badge("🌙", "30 gün seri", "30 gün aralıksız 5 vakit", stats.best >= 30),
            Badge("🌅", "Sabahçı", "40 sabah namazı", sabah >= 40),
            Badge("💯", "100 vakit", "Toplam 100 vakit", total >= 100),
            Badge("🏅", "500 vakit", "Toplam 500 vakit", total >= 500),
            Badge("👑", "1000 vakit", "Toplam 1000 vakit", total >= 1000),
        )
    }
    val earned = badges.count { it.earned }
    val cs = MaterialTheme.colorScheme
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Rozetler", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("$earned / ${badges.size}", style = MaterialTheme.typography.labelLarge, color = cs.primary, fontWeight = FontWeight.Bold)
            }
            badges.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { b ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                .background(if (b.earned) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f))
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .alpha(if (b.earned) 1f else 0.45f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(b.emoji, fontSize = 26.sp)
                            Text(b.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1)
                            Text(b.desc, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = cs.onSurfaceVariant, maxLines = 2, lineHeight = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Genel toplamlar: toplam kılınan vakit, tam gün sayısı, bu yıl. */
@Composable
fun TotalsRow(history: Map<String, Set<Vakit>>) {
    val t = remember(history) {
        val total = history.values.sumOf { s -> s.count { it.isPrayer } }
        val full = history.values.count { it.containsAll(Vakit.prayers) }
        val active = history.values.count { s -> s.any { it.isPrayer } }
        Triple(total, full, active)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(
            Triple("🕌", "${t.first}", "toplam vakit"),
            Triple("✅", "${t.second}", "tam gün"),
            Triple("📆", "${t.third}", "aktif gün"),
        ).forEach { (e, v, l) ->
            Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(e, fontSize = 20.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(v, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(l, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
