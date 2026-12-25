package app.namaztakip.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.alarm.AlarmScheduler
import app.namaztakip.content.KerahatTime
import app.namaztakip.content.Nafile
import app.namaztakip.data.PrayerDay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val hm = DateTimeFormatter.ofPattern("HH:mm")

/** Şu an kerahat vaktindeysek veya 20 dakika içinde başlayacaksa ana sayfanın en üstünde görünen uyarı. */
@Composable
fun KerahatBanner(today: PrayerDay, now: ZonedDateTime, onClick: () -> Unit) {
    val list = remember(today) { Nafile.kerahat(today) }
    val active = list.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val soon = list.firstOrNull { it.start.isAfter(now) && Duration.between(now, it.start).toMinutes() < 20 }
    val k = active ?: soon ?: return
    val pulse by rememberInfiniteTransition(label = "k").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a",
    )
    val colors = if (active != null) listOf(Color(0xFFC62828), Color(0xFF7F1414)) else listOf(Color(0xFFE07A1F), Color(0xFF8A4310))
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(colors))
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Text("⛔", fontSize = 24.sp, modifier = if (active != null) Modifier.alpha(pulse) else Modifier)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            if (active != null) {
                val left = Duration.between(now, k.end).toMinutes() + 1
                Text("Kerahat vakti · Şu an namaz kılınmaz", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${k.name} · ${k.end.format(hm)}'e kadar ($left dk)", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
            } else {
                val left = Duration.between(now, k.start).toMinutes() + 1
                Text("Kerahat vakti $left dk sonra başlıyor", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${k.start.format(hm)} – ${k.end.format(hm)} arası namaz kılınmaz", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("›", color = Color.White, fontSize = 26.sp)
    }
}

private data class KerahatRule(val emoji: String, val title: String, val text: String)

private val tightRules = listOf(
    KerahatRule("🌅", "Güneş doğarken",
        "Güneş doğmaya başladığı andan, bir mızrak boyu yükselene kadar (yaklaşık 45 dakika). Bu sürede sabah namazı da dahil hiçbir namaz kılınmaz. Sabah namazını kılamadan güneş doğarsa, kerahat vakti çıktıktan sonra kaza edilir."),
    KerahatRule("☀️", "Güneş tepedeyken (istiva)",
        "Güneşin tam tepede olduğu, gölgenin en kısa olduğu an. Diyanet, öğle vaktinden önceki yaklaşık 45 dakikayı ihtiyaten bu vakit olarak gösterir. Öğle ezanı okununca kerahat biter."),
    KerahatRule("🌇", "Güneş batarken",
        "Güneşin sararıp gözü kamaştırmayacak hale geldiği andan batana kadar (yaklaşık 45 dakika). Tek istisna: O günün ikindi namazı henüz kılınmadıysa, kerahatle de olsa bu sürede kılınır; ertesi güne bırakılmaz."),
)

private val nafileRules = listOf(
    KerahatRule("🕋", "Sabah namazının farzından sonra",
        "Farzı kıldıktan sonra güneş doğana kadar nafile namaz kılınmaz. Kaza namazı, cenaze namazı ve tilavet secdesi yapılabilir."),
    KerahatRule("🌤️", "İkindi namazının farzından sonra",
        "İkindinin farzını kıldıktan sonra güneş sararana kadar nafile kılınmaz. Bu arada kaza namazı kılınabilir."),
    KerahatRule("🕌", "Diğer durumlar",
        "Cuma ve bayram hutbesi okunurken, farz namaz için kamet getirilirken ve vakit daralmışken farzı bırakıp nafileyle meşgul olmak mekruhtur."),
)

/** Keşfet'teki "Kerahat Vakitleri" bölümü. */
@Composable
fun KerahatScreen(vm: MainViewModel) {
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notif by remember { mutableStateOf(AlarmScheduler.kerahatEnabled(context)) }
    val today = days.firstOrNull { it.date == LocalDate.now().toString() }
    val cs = MaterialTheme.colorScheme

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFB3412F), Color(0xFF6B1F14)))).padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("⛔ Kerahat vakti nedir?", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Kerahat, sözlükte \"hoş görülmeyen\" demektir. Peygamberimiz (s.a.v.) güneş doğarken, tam tepedeyken ve batarken namaz kılmayı yasaklamıştır (Müslim, Müsâfirîn 293). " +
                            "Bu vakitler güneşe tapanların ibadet zamanlarına denk geldiği için, onlara benzememek amacıyla bu sürelerde namaz kılınmaz.",
                        color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        today?.let { day ->
            item {
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Bugünün kerahat vakitleri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Nafile.kerahat(day).forEach { k -> KerahatRow(k, now) }
                        Text("Saatler Diyanet vakitlerinden yaklaşık olarak hesaplanır.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Kerahat başlayınca bildir", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Günde üç kez kısa bir uyarı gelir.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Switch(checked = notif, onCheckedChange = {
                        notif = it; AlarmScheduler.setKerahatEnabled(context, it)
                        scope.launch { AlarmScheduler.scheduleAll(context) }
                    })
                }
            }
        }
        item { SectionHeader("Hiçbir namazın kılınmadığı üç vakit") }
        tightRules.forEach { r -> item { RuleCard(r, Color(0xFFC62828)) } }
        item {
            Text(
                "Bu üç vakitte farz, vacip, kaza ve nafile namaz kılınmaz; tilavet secdesi yapılmaz. O vakitte hazır olan cenazenin namazı ise kılınabilir.",
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        item { SectionHeader("Yalnızca nafilenin kılınmadığı vakitler") }
        nafileRules.forEach { r -> item { RuleCard(r, Color(0xFFE07A1F)) } }
        item {
            Text(
                "Kaynak: Diyanet İşleri Başkanlığı, İlmihal I (Hanefî mezhebi). Diğer mezheplerde küçük farklar vardır.",
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(4.dp),
            )
        }
    }
}

@Composable
private fun KerahatRow(k: KerahatTime, now: ZonedDateTime) {
    val active = !now.isBefore(k.start) && now.isBefore(k.end)
    val past = !now.isBefore(k.end)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (active) Color(0xFFC62828).copy(alpha = 0.15f) else Color.Transparent).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(if (active) Color(0xFFC62828) else if (past) Color.Gray else Color(0xFFE07A1F)))
        Spacer(Modifier.width(10.dp))
        Text(k.name + if (active) " · şu an" else "", modifier = Modifier.weight(1f), fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
        Spacer(Modifier.width(8.dp))
        Text("${k.start.format(hm)} – ${k.end.format(hm)}", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun RuleCard(r: KerahatRule, color: Color) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f))) {
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(r.emoji, fontSize = 26.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(r.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
                Text(r.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
