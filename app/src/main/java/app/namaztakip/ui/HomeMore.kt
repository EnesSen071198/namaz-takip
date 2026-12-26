package app.namaztakip.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.DiniGunler
import app.namaztakip.content.Sahabeler
import app.namaztakip.content.Tarih
import app.namaztakip.widget.WidgetPin
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Ana sayfanın alt kısmı: aşağı kaydırdıkça devam eden kartlar. */
@Composable
fun HomeMoreCards(onNavigate: (Tab, ExploreSection?) -> Unit) {
    SectionHeader("Yaklaşan mübarek günler", trailing = "Tümü ›", onTrailing = { onNavigate(Tab.GUNLER, null) })
    UpcomingDaysCard { onNavigate(Tab.GUNLER, null) }
    RamazanCountdownCard { onNavigate(Tab.RAMAZAN, null) }
    SectionHeader("Günün sahabesi", trailing = "Tümü ›", onTrailing = { onNavigate(Tab.EXPLORE, ExploreSection.SAHABE) })
    DailyFikihCard(Sahabeler.sections, listOf(Color(0xFF8A2F8A), Color(0xFF46204A))) { onNavigate(Tab.EXPLORE, ExploreSection.SAHABE) }
    SectionHeader("İslam tarihinden", trailing = "Tümü ›", onTrailing = { onNavigate(Tab.EXPLORE, ExploreSection.TARIH) })
    DailyFikihCard(Tarih.sections, listOf(Color(0xFF9A4A26), Color(0xFF4E2817))) { onNavigate(Tab.EXPLORE, ExploreSection.TARIH) }
    KidsPromoCard { onNavigate(Tab.EXPLORE, ExploreSection.COCUK) }
    SectionHeader("Ana ekran widget'ları")
    WidgetsCard()
    Text(
        "“Amellerin Allah katında en sevimlisi, az da olsa devamlı olanıdır.” (Buhârî)",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun UpcomingDaysCard(onClick: () -> Unit) {
    val today = remember { LocalDate.now() }
    val upcoming = remember { DiniGunler.list.filter { !it.date.plusDays(it.days - 1L).isBefore(today) }.take(4) }
    if (upcoming.isEmpty()) return
    val fmt = DateTimeFormatter.ofPattern("d MMMM EEEE", Locale.forLanguageTag("tr-TR"))
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.clickable(onClick = onClick)) {
        Column(Modifier.padding(vertical = 6.dp)) {
            upcoming.forEachIndexed { i, g ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                val left = ChronoUnit.DAYS.between(today, g.date)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(g.emoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(g.date.format(fmt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        if (left <= 0) "Bugün" else "$left gün",
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RamazanCountdownCard(onClick: () -> Unit) {
    val today = remember { LocalDate.now() }
    val range = remember { RamazanTakvim.range(today) } ?: return
    val inRamadan = !today.isBefore(range.first) && today.isBefore(range.second)
    val context = LocalContext.current
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1A1446), Color(0xFF4B2A7A), Color(0xFFB0567A))))
            .clickable(onClick = onClick).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("🌙 Ramazan", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                Text(
                    if (inRamadan) "Ramazan'ın ${ChronoUnit.DAYS.between(range.first, today) + 1}. günü" else "${ChronoUnit.DAYS.between(today, range.first)} gün kaldı",
                    color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light,
                )
                Text("Oruç, teravih ve hatim takibi", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "➕ Widget", color = Color.White, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f))
                    .clickable { WidgetPin.request(context, app.namaztakip.widget.RamazanWidget::class.java) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun DailyFikihCard(list: List<app.namaztakip.content.FikihSection>, colors: List<Color>, onClick: () -> Unit) {
    if (list.isEmpty()) return
    val s = remember(list) { list[Math.floorMod(LocalDate.now().toEpochDay(), list.size.toLong()).toInt()] }
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(colors)),
                contentAlignment = Alignment.Center,
            ) { Text(s.emoji, fontSize = 24.sp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(s.intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text("Devamını oku ›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
private fun KidsPromoCard(onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFC857), Color(0xFFFF8C61)))).clickable(onClick = onClick).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Çocuk Köşesi", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Elif-Bâ, Elif cüzü, kıssalar ve oyunlar", color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
            }
            Text("🧸", fontSize = 34.sp)
        }
    }
}

@Composable
private fun WidgetsCard() {
    val context = LocalContext.current
    val items = listOf(
        Triple("🕌", "Vakitler", app.namaztakip.widget.TimesWidget::class.java),
        Triple("⏳", "Sıradaki vakit", app.namaztakip.widget.NextPrayerWidget::class.java),
        Triple("🌙", "Ramazan", app.namaztakip.widget.RamazanWidget::class.java),
        Triple("📅", "Mübarek gün", app.namaztakip.widget.GunWidget::class.java),
        Triple("📖", "Günün ayeti", app.namaztakip.widget.DailyWidget::class.java),
        Triple("✨", "Günün esması", app.namaztakip.widget.EsmaWidget::class.java),
    )
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Dokun, ana ekranına eklensin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { (emoji, label, cls) ->
                    Column(
                        Modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable { WidgetPin.request(context, cls) }.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(emoji, fontSize = 24.sp)
                        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}
