package app.namaztakip.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.alarm.NotifStyle
import app.namaztakip.alarm.PinnedNotification
import kotlinx.coroutines.launch

/** Sabit vakit bildiriminde neyin görüneceğini seçme + canlı önizleme. */
@Composable
fun NotifStyleCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var accent by remember { mutableIntStateOf(NotifStyle.accent(context)) }
    var bg by remember { mutableIntStateOf(NotifStyle.bg(context)) }
    fun refresh() { tick++; scope.launch(kotlinx.coroutines.Dispatchers.IO) { PinnedNotification.update(context) } }

    val options = listOf(
        Triple("pn_countdown", "Geri sayım", "Sıradaki vakte kalan süre"),
        Triple("pn_big", "Büyük yazı", "Geri sayım daha büyük görünür"),
        Triple("pn_place", "Şehir adı", "Sağ üstte konum"),
        Triple("pn_count", "Günün sayacı", "Kılınan namaz sayısı (0/5)"),
        Triple("pn_expand", "Açılınca tüm vakitler", "Bildirimi genişletince 6 vakit"),
        Triple("pn_gunes", "Güneş vaktini göster", "Kapalıysa yalnız namaz vakitleri"),
        Triple("pn_button", "\"Kıldım\" düğmesi", "Bildirimden namazı işaretle"),
    )
    val values = remember(tick) {
        mapOf(
            "pn_countdown" to NotifStyle.countdown(context), "pn_big" to NotifStyle.bigText(context),
            "pn_place" to NotifStyle.place(context), "pn_count" to NotifStyle.count(context),
            "pn_expand" to NotifStyle.expand(context), "pn_gunes" to NotifStyle.showGunes(context),
            "pn_button" to NotifStyle.button(context),
        )
    }
    val ac = Color(NotifStyle.accents[accent].second)

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Bildirim görünümü", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Bildirim çubuğundaki vakit kartında neyin görüneceğini sen seç.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Önizleme
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(NotifStyle.backgrounds[bg].third.map { Color(it) })).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("İmsak vaktine · 06:07", color = Color.White.copy(alpha = 0.8f),
                            fontSize = if (values["pn_countdown"] == true) 13.sp else if (values["pn_big"] == true) 20.sp else 16.sp)
                        if (values["pn_countdown"] == true) Text("8:23:13", color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = if (values["pn_big"] == true) 30.sp else 22.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (values["pn_place"] == true) Text("Adıyaman", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        if (values["pn_count"] == true) Text("✓ 0/5", color = ac, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                if (values["pn_expand"] == true) {
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        listOf("İmsak" to "06:06", "Güneş" to "07:34", "Öğle" to "12:32", "İkindi" to "15:00", "Akşam" to "17:21", "Yatsı" to "18:43")
                            .filter { values["pn_gunes"] == true || it.first != "Güneş" }
                            .forEachIndexed { i, (l, t) ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(l, color = if (i == 0) ac else Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                                    Text(t, color = if (i == 0) ac else Color.White, fontSize = 13.sp)
                                }
                            }
                    }
                }
                if (values["pn_button"] == true) Text("Yatsı kıldım ✓", color = Color.White, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
            }

            Text("Arka plan", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NotifStyle.backgrounds.forEachIndexed { i, (label, _, cols) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(width = 56.dp, height = 38.dp).clip(RoundedCornerShape(12.dp))
                                .background(androidx.compose.ui.graphics.Brush.horizontalGradient(cols.map { Color(it) }))
                                .then(if (i == bg) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else Modifier)
                                .clickable { bg = i; NotifStyle.setBg(context, i); refresh() },
                        )
                        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
            Text("\"Sistem\" telefonunun kendi bildirim rengini kullanır. Renkli arka planlarda yazılar beyaz olur.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Vurgu rengi", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NotifStyle.accents.forEachIndexed { i, (_, c) ->
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(Color(c))
                            .then(if (i == accent) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { accent = i; NotifStyle.setAccent(context, i); refresh() },
                    )
                }
            }
            options.forEach { (key, title, sub) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.bodyLarge)
                        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = values[key] == true, onCheckedChange = { NotifStyle.set(context, key, it); refresh() })
                }
            }
        }
    }
}
