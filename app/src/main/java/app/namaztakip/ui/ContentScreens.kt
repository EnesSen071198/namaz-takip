package app.namaztakip.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun NafileScreen(vm: MainViewModel) {
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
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
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(times) { t ->
            val active = !now.isBefore(t.start) && now.isBefore(t.end)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(t.rekat, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            "${t.start.format(hm)} – ${t.end.format(hm)}",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (active) Text("Şu an vakti", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(t.info, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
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
}

@Composable
fun DailyScreen() {
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(DailyKind.entries) { kind ->
            val item = DailyContent.forDate(kind)
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(kind.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, "${item.text}\n(${item.source})\n\nSalahly")
                            context.startActivity(Intent.createChooser(send, "Paylaş"))
                        }) { Icon(Icons.Default.Share, contentDescription = "Paylaş") }
                    }
                    Text("“${item.text}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
                    Spacer(Modifier.height(6.dp))
                    Text(item.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Text(
                "Metinler her gün değişir. Ayet ve dua mealleri Diyanet İşleri Başkanlığı meali esas alınarak verilmiştir.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
fun FikihScreen() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(Fikih.sections.size) { i ->
            val s = Fikih.sections[i]
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().clickable { open = if (open == i) -1 else i }.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(s.emoji, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(12.dp))
                        Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(if (open == i) "−" else "+", style = MaterialTheme.typography.titleLarge)
                    }
                    AnimatedVisibility(open == i) {
                        Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(s.intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            s.items.forEachIndexed { j, (title, body) ->
                                if (j > 0) HorizontalDivider()
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Hanefî mezhebine göre özet bilgidir. Kaynak: Diyanet İşleri Başkanlığı İlmihali. Ayrıntı için din görevlisine danışabilirsiniz.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Suppress("unused")
private fun ZonedDateTime.hm() = format(hm)
