package app.namaztakip.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import app.namaztakip.content.DiniGunler
import app.namaztakip.data.Vakit
import java.time.Duration
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Ramazan günlerinin oruç, teravih, hatim ve günlük hedef kayıtları (yalnız cihazda). */
private class RamazanStore(context: Context) {
    private val p = context.getSharedPreferences("ramazan", Context.MODE_PRIVATE)
    fun get(key: String) = p.getBoolean(key, false)
    fun set(key: String, v: Boolean) = p.edit().putBoolean(key, v).apply()
    fun int(key: String) = p.getInt(key, 0)
    fun setInt(key: String, v: Int) = p.edit().putInt(key, v).apply()
}

object RamazanTakvim {
    /** Diyanet takviminden Ramazan'ın ilk günü ve bayramın ilk günü. */
    fun range(today: LocalDate = LocalDate.now()): Pair<LocalDate, LocalDate>? {
        val starts = DiniGunler.list.filter { it.name == "Ramazan başlangıcı" }
        val bayrams = DiniGunler.list.filter { it.name == "Ramazan Bayramı" }
        val start = starts.map { it.date }.sorted().firstOrNull { s ->
            val end = bayrams.map { it.date }.filter { it.isAfter(s) }.minOrNull() ?: s.plusDays(30)
            end.isAfter(today)
        } ?: return null
        val end = bayrams.map { it.date }.filter { it.isAfter(start) }.minOrNull() ?: start.plusDays(30)
        return start to end
    }
}

private val goals = listOf(
    "🕌" to "5 vakit namaz",
    "🌙" to "Teravih",
    "📖" to "1 cüz Kur'an",
    "🤲" to "Dua ve istiğfar",
    "💝" to "Sadaka / iyilik",
    "📿" to "Zikir ve salavat",
)

private val ramazanSozleri = listOf(
    "Ey iman edenler! Oruç sizden öncekilere farz kılındığı gibi size de farz kılındı. Umulur ki korunursunuz." to "Bakara 183",
    "Ramazan ayı, insanlara yol gösterici, doğruyu ve doğruyu eğriden ayırmanın açık delilleri olarak Kur'an'ın indirildiği aydır." to "Bakara 185",
    "Kim inanarak ve sevabını Allah'tan umarak Ramazan orucunu tutarsa geçmiş günahları bağışlanır." to "Buhârî, Îmân 28",
    "Sahur yapın, çünkü sahurda bereket vardır." to "Buhârî, Savm 20",
    "Oruçlu için iki sevinç vardır: biri iftar ettiği zaman, diğeri Rabbine kavuştuğu zaman." to "Buhârî, Savm 9",
    "Kim bir oruçluya iftar ettirirse, oruçlunun sevabından hiçbir şey eksilmeksizin onun kadar sevap kazanır." to "Tirmizî, Savm 82",
    "Oruç bir kalkandır. Oruçlu kötü söz söylemesin, kavga etmesin." to "Buhârî, Savm 9",
    "Kadir gecesi bin aydan daha hayırlıdır." to "Kadr 3",
    "Kim yalan sözü ve onunla amel etmeyi bırakmazsa, Allah'ın onun yemesini içmesini bırakmasına ihtiyacı yoktur." to "Buhârî, Savm 8",
    "Kullarım sana beni sorarlarsa, şüphesiz ben çok yakınım. Bana dua edince dua edenin duasına karşılık veririm." to "Bakara 186",
    "İnsanlar iftarda acele ettikleri sürece hayır üzere olmaya devam ederler." to "Buhârî, Savm 45",
    "Kim Kadir gecesini inanarak ve sevabını umarak ihya ederse geçmiş günahları bağışlanır." to "Buhârî, Savm 6",
)

@Composable
fun RamazanScreen(vm: MainViewModel, onNavigate: (Tab, ExploreSection?) -> Unit) {
    val context = LocalContext.current
    val store = remember { RamazanStore(context) }
    var tick by remember { mutableIntStateOf(0) }
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
    val settings by vm.settings.collectAsState()
    val today = LocalDate.now()
    val range = remember { RamazanTakvim.range(today) }
    val tr = Locale.forLanguageTag("tr-TR")
    val dayFmt = DateTimeFormatter.ofPattern("d MMMM EEEE", tr)
    var openDay by rememberSaveable { mutableStateOf<String?>(null) }

    val ramadanDays = range?.let { (s, e) -> generateSequence(s) { it.plusDays(1) }.takeWhile { it.isBefore(e) }.toList() } ?: emptyList()
    val inRamadan = ramadanDays.contains(today)
    val dayIndex = ramadanDays.indexOf(today)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ScreenTitle("Ramazan", subtitle = "Oruç, teravih, hatim ve iftar", emoji = "🌙") }

        // Üst kart: geri sayım
        item {
            val todayDay = days.firstOrNull { it.date == today.toString() }
            Box {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1A1446), Color(0xFF4B2A7A), Color(0xFFB0567A)))).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when {
                    range == null -> Text("Ramazan takvimi yakında eklenecek.", color = Color.White)
                    inRamadan -> Text("Ramazan'ın ${dayIndex + 1}. günü", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                    else -> Text("Ramazan ${range.first.format(DateTimeFormatter.ofPattern("d MMMM yyyy", tr))}", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                }
                if (range != null && !inRamadan) {
                    val left = ChronoUnit.DAYS.between(today, range.first)
                    Text("$left gün kaldı", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Light)
                    Text("İlk oruç: ${range.first.format(DateTimeFormatter.ofPattern("d MMMM yyyy EEEE", tr))}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    Text("İlk teravih: ${range.first.minusDays(1).format(DateTimeFormatter.ofPattern("d MMMM EEEE", tr))} akşamı", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    Text("Ramazan Bayramı: ${range.second.format(DateTimeFormatter.ofPattern("d MMMM yyyy EEEE", tr))}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
                todayDay?.let { d ->
                    val iftar = d.at(Vakit.AKSAM)
                    val sahur = if (now.isBefore(d.at(Vakit.IMSAK))) d.at(Vakit.IMSAK) else days.firstOrNull { it.date > d.date }?.at(Vakit.IMSAK)
                    val (label, target) = if (now.isBefore(iftar) && !now.isBefore(d.at(Vakit.IMSAK))) "İftara kalan" to iftar else "Sahura kalan" to sahur
                    if (inRamadan) {
                        Text(label, color = Color.White.copy(alpha = 0.85f))
                        Text(
                            target?.let { formatDuration(Duration.between(now, it).coerceAtLeast(Duration.ZERO)) } ?: "--:--",
                            color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Light,
                            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                        TimePill("Sahur (imsak)", d.imsak, Modifier.weight(1f))
                        TimePill("İftar (akşam)", d.aksam, Modifier.weight(1f))
                    }
                }
            }
            WidgetPlusButton(Modifier.align(Alignment.TopEnd).padding(14.dp)) { ctx -> app.namaztakip.widget.WidgetPin.request(ctx, app.namaztakip.widget.RamazanWidget::class.java) }
            }
        }

        // Sahur alarmı
        item {
            val imsakAlarm = settings?.alarmMinutes?.get(Vakit.IMSAK) ?: -1
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⏰ Sahur alarmı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("İmsaktan ne kadar önce uyanmak istersin? Alarm kapatana kadar çalar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-1, 30, 45, 60, 90).forEach { m ->
                            FilterChip(selected = imsakAlarm == m, onClick = { vm.setAlarmMinutes(Vakit.IMSAK, m) }, label = { Text(if (m < 0) "Kapalı" else "$m dk") })
                        }
                    }
                }
            }
        }

        // Oruç ve teravih takvimi
        if (ramadanDays.isNotEmpty()) item {
            tick.let { }
            val oruc = ramadanDays.count { store.get("o_$it") }
            val teravih = ramadanDays.count { store.get("t_$it") }
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Oruç ve teravih takibi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val bas = ramadanDays.first()
                    val bayram = ramadanDays.last().plusDays(1)
                    val uzun = DateTimeFormatter.ofPattern("d MMMM yyyy EEEE", tr)
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF7B5CC4).copy(alpha = 0.16f)).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        val baslik = when {
                            today.isBefore(bas) -> "Ramazan ${bas.format(uzun)} başlıyor"
                            inRamadan -> "Ramazan ${bas.format(uzun)} başladı"
                            else -> "Ramazan ${bas.format(uzun)} başlamıştı"
                        }
                        Text(baslik, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("İlk oruç ${bas.format(DateTimeFormatter.ofPattern("d MMMM", tr))} · İlk teravih ${bas.minusDays(1).format(DateTimeFormatter.ofPattern("d MMMM", tr))} akşamı", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Son oruç ${ramadanDays.last().format(DateTimeFormatter.ofPattern("d MMMM", tr))} · Ramazan Bayramı ${bayram.format(DateTimeFormatter.ofPattern("d MMMM EEEE", tr))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (today.isBefore(bas)) Text("Başlamasına ${ChronoUnit.DAYS.between(today, bas)} gün var", style = MaterialTheme.typography.labelMedium, color = Color(0xFF7B5CC4), fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniStat("Oruç", "$oruc/${ramadanDays.size}", Color(0xFF2E9E6E), Modifier.weight(1f))
                        MiniStat("Teravih", "$teravih/${ramadanDays.size}", Color(0xFF7B5CC4), Modifier.weight(1f))
                    }
                    ramadanDays.chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            week.forEach { d ->
                                val o = store.get("o_$d"); val t = store.get("t_$d")
                                val future = d.isAfter(today)
                                Column(
                                    Modifier.weight(1f).aspectRatio(0.8f).clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                o && t -> Color(0xFF2E9E6E)
                                                o || t -> Color(0xFF2E9E6E).copy(alpha = 0.45f)
                                                d == today -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        )
                                        .clickable(enabled = !future) { openDay = d.toString() },
                                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                                ) {
                                    Text("${ramadanDays.indexOf(d) + 1}", fontWeight = FontWeight.Bold, color = if (o || t) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = if (future) 0.4f else 1f))
                                    if (o || t) Text((if (o) "☾" else "") + (if (t) "✦" else ""), fontSize = 10.sp, color = Color.White)
                                    else Text(d.format(DateTimeFormatter.ofPattern("d MMM", tr)), fontSize = 9.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (future) 0.6f else 1f))
                                }
                            }
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Text("Güne dokun, orucu ve teravihi işaretle. ☾ oruç, ✦ teravih.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider()
                    val kaza = store.int("kaza_oruc")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Kaza orucu borcu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Tuttukça azalt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { store.setInt("kaza_oruc", (kaza - 1).coerceAtLeast(0)); tick++ }) { Text("−", fontSize = 22.sp) }
                        Text("$kaza", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { store.setInt("kaza_oruc", kaza + 1); tick++ }) { Text("+", fontSize = 22.sp) }
                    }
                }
            }
        }

        // Günlük hedefler
        item {
            tick.let { }
            val key = today.toString()
            val done = goals.indices.count { store.get("g_${key}_$it") }
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Bugünün hedefleri", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("$done/${goals.size}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { done / goals.size.toFloat() }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
                    goals.forEachIndexed { i, (e, label) ->
                        val k = "g_${key}_$i"
                        val checked = store.get(k)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { store.set(k, !checked); tick++ },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { store.set(k, it); tick++ })
                            Text("$e  $label", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        // Hatim
        item {
            tick.let { }
            val read = (1..30).count { store.get("cuz_$it") }
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📖 Hatim takibi", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("$read/30 cüz", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { read / 30f }, modifier = Modifier.fillMaxWidth())
                    (1..30).chunked(6).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { c ->
                                val r = store.get("cuz_$c")
                                Box(
                                    Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(10.dp))
                                        .background(if (r) Color(0xFFC08A1E) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { store.set("cuz_$c", !r); tick++ },
                                    contentAlignment = Alignment.Center,
                                ) { Text("$c", color = if (r) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                    if (read == 30) Text("Hatmini tamamladın, Allah kabul etsin. 🤲", fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { (1..30).forEach { store.set("cuz_$it", false) }; tick++ }) { Text("Yeni hatme başla") }
                }
            }
        }

        // Günün sözü
        item {
            val (text, src) = ramazanSozleri[(if (inRamadan) dayIndex else today.dayOfYear) % ramazanSozleri.size]
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0F5C45), Color(0xFF083A2C)))).padding(20.dp),
            ) {
                Text("Günün sözü", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Text("“$text”", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Text(src, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
            }
        }

        // Ramazan'ı nasıl geçiririm
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ramazan'ı nasıl geçirebilirim?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    listOf(
                        "Niyet ve plan" to "Ramazan'dan önce hedef koy: kaç hatim, hangi dualar, kime iftar vereceksin.",
                        "Sahur" to "Sahura kalk, az da olsa bir şey ye. Sahur sünnettir ve bereketlidir. Bol su iç.",
                        "Namaz" to "Beş vakti vaktinde kılmaya özen göster. Akşamları teravihe git.",
                        "Kur'an" to "Her gün 1 cüz okursan Ramazan'da bir hatim yaparsın. Camilerde mukabeleye katılabilirsin.",
                        "Dil ve kalp" to "Oruç yalnız mideyle değil dil, göz ve kalple tutulur. Gıybetten, öfkeden uzak dur.",
                        "Paylaşma" to "İftar sofranı paylaş, ihtiyaç sahiplerini gözet, fitreni bayramdan önce ver.",
                        "Son on gün" to "Kadir gecesini son on gecede ara. İmkân varsa itikâfa gir, geceleri ibadetle ihya et.",
                        "Sağlık" to "İftarda ağır ve yağlı yemeklerden kaçın, yavaş ye. Hastalığın varsa doktoruna danış; hastalar için ruhsat vardır.",
                    ).forEach { (t, b) ->
                        Text(t, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(b, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Kısayollar
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = { onNavigate(Tab.EXPLORE, ExploreSection.ORUC) }, Modifier.weight(1f)) { Text("Oruç rehberi") }
                FilledTonalButton(onClick = { onNavigate(Tab.EXPLORE, ExploreSection.ZEKAT) }, Modifier.weight(1f)) { Text("Fitre ve zekât") }
            }
        }
        item {
            Text(
                "İftar duası: \"Allâhümme leke sumtü ve bike âmentü ve aleyke tevekkeltü ve alâ rızkıke eftartü.\" (Allah'ım! Senin için oruç tuttum, sana inandım, sana güvendim ve senin rızkınla orucumu açtım.)",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start,
            )
        }
    }

    openDay?.let { ds ->
        val d = LocalDate.parse(ds)
        DetailSheet("Ramazan'ın ${ramadanDays.indexOf(d) + 1}. günü", onDismiss = { openDay = null; tick++ }) {
            var o by remember(ds) { mutableStateOf(store.get("o_$ds")) }
            var t by remember(ds) { mutableStateOf(store.get("t_$ds")) }
            Text(d.format(dayFmt), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("☾  Orucumu tuttum", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = o, onCheckedChange = { o = it; store.set("o_$ds", it); tick++ })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦  Teravih kıldım", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = t, onCheckedChange = { t = it; store.set("t_$ds", it); tick++ })
            }
        }
    }
}

@Composable
private fun TimePill(label: String, time: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.14f)).padding(12.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
        Text(time, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, modifier: Modifier) {
    Row(modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.14f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

/** Hilal simgesi (alt menü). */
val CrescentIcon: androidx.compose.ui.graphics.vector.ImageVector =
    androidx.compose.ui.graphics.vector.ImageVector.Builder("crescent", 24.dp, 24.dp, 24f, 24f).apply {
        addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(
                "M14.5,2.5 C9.0,2.5 4.5,7.0 4.5,12.5 C4.5,18.0 9.0,22.5 14.5,22.5 C16.4,22.5 18.2,22.0 19.7,21.0 C15.5,20.3 12.3,16.7 12.3,12.5 C12.3,8.3 15.5,4.7 19.7,4.0 C18.2,3.0 16.4,2.5 14.5,2.5 Z " +
                    "M19.5,8.0 L20.2,9.6 L21.9,9.8 L20.6,10.9 L21.0,12.6 L19.5,11.7 L18.0,12.6 L18.4,10.9 L17.1,9.8 L18.8,9.6 Z"
            ).toNodes(),
            fill = androidx.compose.ui.graphics.SolidColor(Color.Black),
        )
    }.build()

/** Keşfet → Kaza Orucu: borç sayacı, toplu ekleme ve tutulan kaza orucu sayısı. Ramazan sekmesiyle aynı kaydı kullanır. */
@Composable
fun KazaOrucScreen() {
    val context = LocalContext.current
    val store = remember { RamazanStore(context) }
    var tick by remember { mutableIntStateOf(0) }
    tick.let { }
    val borc = store.int("kaza_oruc")
    val tutulan = store.int("kaza_oruc_tutulan")
    var bulk by rememberSaveable { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3D5A98), Color(0xFF1A2550)))).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Kalan kaza orucu", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                Text("$borc gün", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light)
                Text("Şimdiye kadar $tutulan gün kaza ettin", color = Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = { if (borc > 0) { store.setInt("kaza_oruc", borc - 1); store.setInt("kaza_oruc_tutulan", tutulan + 1); tick++ } },
                    enabled = borc > 0,
                ) { Text("✓ Bugün bir kaza orucu tuttum") }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Borcu düzenle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Kaza orucu borcu", Modifier.weight(1f))
                        TextButton(onClick = { store.setInt("kaza_oruc", (borc - 1).coerceAtLeast(0)); tick++ }) { Text("−", fontSize = 22.sp) }
                        Text("$borc", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { store.setInt("kaza_oruc", borc + 1); tick++ }) { Text("+", fontSize = 22.sp) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.material3.OutlinedTextField(
                            bulk, { v -> bulk = v.filter { it.isDigit() }.take(4) }, Modifier.weight(1f),
                            label = { Text("Toplu ekle (gün)") }, singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        )
                        FilledTonalButton(onClick = { bulk.toIntOrNull()?.let { store.setInt("kaza_oruc", borc + it); bulk = ""; tick++ } }) { Text("Ekle") }
                    }
                    Text("Örneğin 3 yıl Ramazan orucu tutamadıysan yaklaşık 3 × 30 = 90 gün ekleyebilirsin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kaza orucu hakkında", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    listOf(
                        "Kimler kaza eder" to "Hastalık, yolculuk, hamilelik, emzirme, hayız ve lohusalık gibi bir sebeple tutulamayan veya bozulan Ramazan oruçları kaza edilir.",
                        "Ne zaman tutulur" to "Bayram günleri dışında yılın her günü tutulabilir. Bir sonraki Ramazan'a kadar tutulması tavsiye edilir, ama gecikirse de borç düşmez.",
                        "Niyet" to "Kaza orucuna geceden ya da en geç imsaktan önce niyet edilmelidir. \"Niyet ettim Allah rızası için kaza orucunu tutmaya\" denir.",
                        "Art arda mı" to "Kaza oruçlarının peş peşe tutulması gerekmez, ayrı ayrı günlerde tutulabilir.",
                        "Kefaret" to "Ramazan orucunu özürsüz ve bilerek bozan, kazanın yanında 60 gün aralıksız kefaret orucu tutar. Bu sayaç kefaret için değil, kaza içindir.",
                    ).forEach { (t, b) ->
                        Text(t, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(b, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Kaynak: Diyanet İşleri Başkanlığı İlmihali.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Sağ üst köşede küçük "+" düğmesi: ana ekrana widget ekler. */
@Composable
fun WidgetPlusButton(modifier: Modifier = Modifier, onClick: (android.content.Context) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Box(
        modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape)
            .background(Color.White.copy(alpha = 0.2f)).clickable { onClick(ctx) }
            .semantics { contentDescription = "Ana ekrana widget ekle" },
        contentAlignment = Alignment.Center,
    ) { Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
}

/** Oruç bölümünün üstünde: Ramazan'ın başlangıç ve bayram tarihleri, kalan gün. */
@Composable
fun RamazanDateCard(onOpen: () -> Unit = {}) {
    val today = remember { LocalDate.now() }
    val range = remember { RamazanTakvim.range(today) } ?: return
    val tr = java.util.Locale.forLanguageTag("tr-TR")
    val fmt = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", tr)
    val inRamadan = !today.isBefore(range.first) && today.isBefore(range.second)
    val days = ChronoUnit.DAYS.between(range.first, range.second)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1A1446), Color(0xFF4B2A7A), Color(0xFFB0567A)))).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("🌙 Ramazan ${range.first.year}", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
        Text(
            if (inRamadan) "Ramazan'ın ${ChronoUnit.DAYS.between(range.first, today) + 1}. günü" else "${ChronoUnit.DAYS.between(today, range.first)} gün kaldı",
            color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light,
        )
        Text("İlk oruç: ${range.first.format(fmt)}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
        Text("İlk teravih: ${range.first.minusDays(1).format(DateTimeFormatter.ofPattern("d MMMM EEEE", tr))} akşamı", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        Text("Ramazan Bayramı: ${range.second.format(fmt)}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        Text("$days gün oruç · Kaynak: Diyanet takvimi", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
    }
}
