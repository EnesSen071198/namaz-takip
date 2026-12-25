package app.namaztakip.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.data.KazaType
import app.namaztakip.data.Vakit
import app.namaztakip.ui.theme.tint
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TrackingScreen(vm: MainViewModel) {
    val history by vm.history.collectAsState()
    val kaza by vm.kaza.collectAsState()
    val stats = remember(history) { computeStats(history) }
    var showBulk by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenTitle("Takip", subtitle = "Namaz takvimin ve kaza borcun", emoji = "📅") }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("🔥 Seri", "${stats.streak} gün", "En iyi: ${stats.best} gün", Modifier.weight(1f))
                StatCard("Bu ay", "%${stats.monthPercent}", "${stats.monthPrayed} vakit kılındı", Modifier.weight(1f))
            }
        }

        item { CalendarCard(history, onSet = vm::setPrayedOn) }

        item { WeekCard(stats) }

        item { TotalsRow(history) }

        item { VakitBreakdownCard(history) }

        item { BadgesCard(history, stats) }

        item {
            val total = kaza.values.sum()
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Kaza borcu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Text("Toplam $total vakit", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FilledTonalButton(onClick = { showBulk = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Toplu ekle")
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    KazaType.entries.forEach { t ->
                        KazaRow(t, kaza[t] ?: 0, onMinus = { vm.addKaza(t, -1) }, onPlus = { vm.addKaza(t, 1) })
                    }
                    Text(
                        "Bir kaza kıldığınızda − ile düşürün.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showBulk) BulkKazaDialog(onDismiss = { showBulk = false }, onAdd = { vm.addKazaDays(it); showBulk = false })
}

@Composable
private fun StatCard(title: String, value: String, sub: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun WeekCard(stats: Stats) {
    val tr = Locale.forLanguageTag("tr-TR")
    val cs = MaterialTheme.colorScheme
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp)) {
            Text("Son 7 gün", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(56.dp))
                stats.last7.forEach { (d, _) ->
                    Text(
                        d.dayOfWeek.getDisplayName(TextStyle.SHORT, tr),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Vakit.prayers.forEach { v ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(v.prayerLabel, modifier = Modifier.width(56.dp), style = MaterialTheme.typography.bodySmall)
                    stats.last7.forEach { (_, set) ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.size(18.dp).clip(CircleShape)
                                    .background(if (v in set) cs.primary else cs.outlineVariant)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KazaRow(t: KazaType, count: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(t.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = onMinus, enabled = count > 0) {
            Text("−", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            count.toString(),
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        FilledTonalIconButton(onClick = onPlus) {
            Text("+", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BulkKazaDialog(onDismiss: () -> Unit, onAdd: (Int) -> Unit) {
    var years by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("") }
    val total = (years.toIntOrNull() ?: 0) * 365 + (days.toIntOrNull() ?: 0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Toplu kaza ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kılamadığınız süreyi girin. Her vakte (vitir dahil) bu kadar gün eklenir.")
                OutlinedTextField(
                    value = years, onValueChange = { years = it.filter(Char::isDigit).take(2) },
                    label = { Text("Yıl") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = days, onValueChange = { days = it.filter(Char::isDigit).take(5) },
                    label = { Text("Gün") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text("Her vakte $total eklenecek.", fontWeight = FontWeight.SemiBold)
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(total) }, enabled = total > 0) { Text("Ekle") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}

/** Aylık namaz takvimi: her gün kılınan vakit sayısına göre renklenir; güne dokununca vakitler işaretlenir. */
@Composable
private fun CalendarCard(history: Map<String, Set<Vakit>>, onSet: (java.time.LocalDate, Vakit, Boolean) -> Unit) {
    val today = remember { java.time.LocalDate.now() }
    var month by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(today.withDayOfMonth(1).toString()) }
    val first = java.time.LocalDate.parse(month)
    var open by remember { mutableStateOf<java.time.LocalDate?>(null) }
    val tr = Locale.forLanguageTag("tr-TR")
    val cs = MaterialTheme.colorScheme
    val accent = app.namaztakip.ui.theme.LocalAccent.current
    val minMonth = today.minusMonths(12).withDayOfMonth(1)

    val days = (0 until first.lengthOfMonth()).map { first.plusDays(it.toLong()) }
    val prayedInMonth = days.sumOf { d -> history[d.toString()]?.count { it in Vakit.prayers } ?: 0 }
    val fullDays = days.count { d -> history[d.toString()]?.containsAll(Vakit.prayers) == true }

    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = { month = first.minusMonths(1).toString() }, enabled = first > minMonth) {
                    Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        first.month.getDisplayName(TextStyle.FULL, tr).replaceFirstChar { it.titlecase(tr) } + " ${first.year}",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    )
                    Text("$prayedInMonth vakit · $fullDays tam gün", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                FilledTonalIconButton(onClick = { month = first.plusMonths(1).toString() }, enabled = first.plusMonths(1) <= today) {
                    Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                java.time.DayOfWeek.entries.forEach { d ->
                    Text(
                        d.getDisplayName(TextStyle.SHORT, tr), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant,
                    )
                }
            }
            val lead = first.dayOfWeek.value - 1
            val cells = List(lead) { null } + days
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    (0 until 7).forEach { i ->
                        val d = week.getOrNull(i)
                        Box(Modifier.weight(1f).padding(2.dp).height(46.dp), contentAlignment = Alignment.Center) {
                            if (d != null) {
                                val n = history[d.toString()]?.count { it in Vakit.prayers } ?: 0
                                val future = d > today
                                val bg = when {
                                    future -> androidx.compose.ui.graphics.Color.Transparent
                                    n == 5 -> cs.primary
                                    n > 0 -> androidx.compose.ui.graphics.lerp(cs.surfaceVariant, cs.primary, 0.18f + 0.14f * n)
                                    else -> cs.surfaceVariant.copy(alpha = 0.6f)
                                }
                                val fg = if (n >= 4 && !future) cs.onPrimary else if (future) cs.onSurfaceVariant.copy(alpha = 0.4f) else cs.onSurface
                                Column(
                                    Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(bg)
                                        .then(if (d == today) Modifier.border(2.dp, accent, RoundedCornerShape(12.dp)) else Modifier)
                                        .then(if (!future) Modifier.clickable { open = d } else Modifier),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text("${d.dayOfMonth}", color = fg, fontWeight = if (d == today) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp)
                                    if (!future && n > 0) Text("$n/5", color = fg.copy(alpha = 0.85f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Az", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                (0..5).forEach { n ->
                    Box(
                        Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(
                            if (n == 5) cs.primary else if (n == 0) cs.surfaceVariant else androidx.compose.ui.graphics.lerp(cs.surfaceVariant, cs.primary, 0.18f + 0.14f * n)
                        )
                    )
                }
                Text("5 vakit", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text("Güne dokun, vakitleri işaretle", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }
    }

    open?.let { d ->
        val set = history[d.toString()] ?: emptySet()
        DetailSheet(
            d.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", tr)),
            onDismiss = { open = null },
        ) {
            Text("${set.count { it in Vakit.prayers }}/5 vakit kılındı", color = cs.onSurfaceVariant)
            Vakit.prayers.forEach { v ->
                val on = v in set
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (on) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f))
                        .clickable { onSet(d, v, !on) }.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(v.tint()))
                    Spacer(Modifier.width(12.dp))
                    Text(v.prayerLabel, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(if (on) "✓ Kıldım" else "Kılmadım", fontWeight = FontWeight.SemiBold, color = if (on) cs.primary else cs.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = { Vakit.prayers.forEach { onSet(d, it, true) } }, modifier = Modifier.weight(1f)) { Text("Hepsini kıldım") }
                TextButton(onClick = { Vakit.prayers.forEach { onSet(d, it, false) } }, modifier = Modifier.weight(1f)) { Text("Temizle") }
            }
        }
    }
}
