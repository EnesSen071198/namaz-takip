package app.namaztakip.ui

import android.content.Context
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import app.namaztakip.content.FSurah
import app.namaztakip.content.Hatim
import app.namaztakip.content.Mushaf
import app.namaztakip.content.QuranAudio
import kotlinx.coroutines.launch
import app.namaztakip.content.SureInfo
import app.namaztakip.content.Sureler

/** Alt menü için açık kitap simgesi. */
val QuranIcon: ImageVector = ImageVector.Builder("quran", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 6.5f)
        curveTo(10.2f, 5.2f, 7.6f, 4.6f, 4f, 4.8f); lineTo(3f, 4.9f); lineTo(3f, 18.2f); lineTo(4f, 18.1f)
        curveTo(7.4f, 17.9f, 9.9f, 18.5f, 11.4f, 19.7f); lineTo(12f, 20.2f); lineTo(12.6f, 19.7f)
        curveTo(14.1f, 18.5f, 16.6f, 17.9f, 20f, 18.1f); lineTo(21f, 18.2f); lineTo(21f, 4.9f); lineTo(20f, 4.8f)
        curveTo(16.4f, 4.6f, 13.8f, 5.2f, 12f, 6.5f); close()
        moveTo(11f, 17.6f); curveTo(9.4f, 16.7f, 7.3f, 16.2f, 5f, 16.2f); lineTo(5f, 6.8f)
        curveTo(7.5f, 6.8f, 9.5f, 7.4f, 11f, 8.3f); close()
        moveTo(19f, 16.2f); curveTo(16.7f, 16.2f, 14.6f, 16.7f, 13f, 17.6f); lineTo(13f, 8.3f)
        curveTo(14.5f, 7.4f, 16.5f, 6.8f, 19f, 6.8f); close()
    }
}.build()


/** Okuyucuya ne açılacak: sûre, ayet aralığı, başlangıç ayeti, varsa elle yazılmış okunuşlu kayıt. */
internal data class ReadArgs(val surah: Int, val from: Int, val to: Int, val start: Int, val fav: Int) {
    fun enc() = "$surah:$from:$to:$start:$fav"
    companion object { fun dec(s: String) = s.split(":").map { it.toInt() }.let { ReadArgs(it[0], it[1], it[2], it[3], it[4]) } }
}

private fun favOrder(i: SureInfo) = when (i.no) { 1 -> 0; 2255 -> 1; 2285 -> 2; else -> i.no + 10 }

@Composable
fun QuranScreen() {
    val context = LocalContext.current
    val quran by produceState(Mushaf.cached(), Unit) { value = Mushaf.load(context) }
    var reading by rememberSaveable { mutableStateOf<String?>(null) }
    var kurs by rememberSaveable { mutableStateOf(false) }
    var dua by rememberSaveable { mutableStateOf(-1) }
    var planDialog by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var tick by remember { mutableIntStateOf(0) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var section by rememberSaveable { mutableIntStateOf(0) }
    var juzDlg by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }

    if (kurs) {
        BackHandler { kurs = false }
        Column(Modifier.fillMaxSize()) {
            ScreenTitle("Kur'an Öğreniyorum", onBack = { kurs = false })
            Box(Modifier.weight(1f)) { KuranOgrenScreen() }
        }
        return
    }
    reading?.let { r ->
        BackHandler { reading = null; tick++ }
        MushafReader(ReadArgs.dec(r)) { reading = null; tick++ }
        return
    }
    fun openFav(i: SureInfo) { reading = ReadArgs(i.surah, i.from, i.from + i.okunus.size - 1, i.from, i.no).enc() }
    fun openAt(surah: Int, ayah: Int) {
        val fav = Sureler.list.firstOrNull { it.no == surah && it.surah == surah }
        reading = ReadArgs(surah, 1, 0, ayah, fav?.no ?: 0).enc()
    }
    val favs = remember { Sureler.list.sortedBy { favOrder(it) } }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) { ScreenTitle("Kur'an-ı Kerim", subtitle = "Oku, dinle, anla, hatmet", emoji = "📖") }
        item(span = { GridItemSpan(2) }) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("📖 Oku", "🕋 Sûreler", "📚 Cüzler", "🤲 Dualar").forEachIndexed { i, l ->
                    FilterChip(selected = section == i, onClick = { section = i }, label = { Text(l, fontWeight = if (section == i) FontWeight.Bold else null) })
                }
            }
        }

        // Kaldığın yer + hatim
        if (section == 0) item(span = { GridItemSpan(2) }) {
            tick.let { }
            val read = Hatim.count(context)
            val goal = Hatim.dailyGoal(context)
            val today = Hatim.todayCount(context)
            val lastS = Hatim.lastSurah(context)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22)))).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hatim", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                        Text("$read / ${Mushaf.PAGES} sayfa", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light)
                    }
                    Text("%${read * 100 / Mushaf.PAGES}", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { read / Mushaf.PAGES.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = Color(0xFFF2C45A), trackColor = Color.White.copy(alpha = 0.2f),
                )
                Text(
                    when {
                        goal > 0 -> "Hedef: ${Hatim.targetDays(context)} günde hatim · Bugün $today / $goal sayfa"
                        else -> "Plan yapmak için \"Hatim planı\"na dokun. Okuduğun her sayfanın sonunda \"Okudum\" de."
                    } + (if (Hatim.completed(context) > 0) " · ${Hatim.completed(context)} hatim tamamlandı" else ""),
                    color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (quran == null) return@Button
                        if (lastS > 0) openAt(lastS, Hatim.lastAyah(context))
                        else Mushaf.firstAyahOfPage(Hatim.firstUnread(context))?.let { (s, a) -> openAt(s, a) }
                    }, modifier = Modifier.weight(1f)) {
                        Text(if (lastS > 0) "Devam: ${Mushaf.name(lastS)} ${Hatim.lastAyah(context)}" else "Okumaya başla", maxLines = 1)
                    }
                    OutlinedButton(onClick = { planDialog = true }) { Text("Hatim planı", color = Color.White) }
                }
            }
        }

        // Kur'an Öğreniyorum
        if (section == 0) item(span = { GridItemSpan(2) }) {
            val done = remember(tick) { KuranOgren.kurs.done(context).size }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2E5E8C), Color(0xFF6B3FA0))))
                    .clickable { kurs = true }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🎓", fontSize = 34.sp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Kur'an Öğreniyorum", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Harflerden tecvide 25 ders · $done / ${KuranOgren.dersler.size} tamamlandı", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
                Text("›", color = Color.White, fontSize = 30.sp)
            }
        }

        if (section == 0) item(span = { GridItemSpan(2) }) { YasinCard { openAt(36, 1) } }
        if (section == 0) item(span = { GridItemSpan(2) }) { GroupHeader("⭐", "Sık okunanlar · okunuşlu", MaterialTheme.colorScheme.primary) }
        if (section == 0) items(favs.size) { i ->
            val s = favs[i]
            GridTile(
                title = s.name,
                subtitle = "${s.meaning} · ${s.okunus.size} ayet",
                colors = TilePalette.of(i),
                height = 130.dp,
                badge = if (s.surah == s.no) s.no.toString() else null,
                top = { Text(if (s.surah == s.no) (quran?.surahs?.getOrNull(s.no - 1)?.ar?.removePrefix("سُورَةُ ")?.trim() ?: "") else "۝", color = Color.White, fontSize = 22.sp) },
            ) { openFav(s) }
        }

        if (section == 2) {
            val pagesRead = tick.let { Hatim.readPages(context) }
            item(span = { GridItemSpan(2) }) {
                Text("Cüze dokun: kaldığın sayfayı yaz ya da okumaya devam et. Okuyucuda sayfa sonlarında \"Okudum\" dedikçe de ilerleme dolar.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (quran == null) item(span = { GridItemSpan(2) }) { Text("Yükleniyor...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else items(30) { idx ->
                val j = idx + 1
                val info = remember(j, quran) {
                    val ay = quran!!.surahs.flatMap { su -> su.ayahs.filter { it.j == j }.map { su.no to it } }
                    Triple(ay.firstOrNull(), ay.minOfOrNull { it.second.p } ?: 1, ay.maxOfOrNull { it.second.p } ?: 1)
                }
                val (first, p1, p2) = info
                val total = p2 - p1 + 1
                val done = (p1..p2).count { pagesRead.getOrElse(it - 1) { false } }
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(if (done == total) Color(0xFF2E7D32).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { juzDlg = Triple(j, p1, p2) }.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$j. Cüz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (done == total) Text("✓", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                    Text(first?.let { "${Mushaf.name(it.first)} ${it.second.n}" } ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    Text("Sayfa $p1–$p2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(progress = { done / total.toFloat() }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                    val at = Hatim.juzPage(context, j)
                    Text(if (done == total) "Bitti · $total sayfa" else if (at in p1..p2) "Kaldığın: sayfa $at · $done/$total" else "$done / $total sayfa",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (section == 1) item(span = { GridItemSpan(2) }) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("Sûre ara: Yâsîn, Mülk, 36...") }, singleLine = true, shape = RoundedCornerShape(16.dp))
        }
        val readSet = tick.let { Hatim.readSurahs(context) }
        if (section == 1) item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📗 ${readSet.size} / 114 sûre okundu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("%${readSet.size * 100 / 114}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { readSet.size / 114f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tümü (114)", "✓ Okuduklarım (${readSet.size})", "Kalanlar (${114 - readSet.size})").forEachIndexed { i, l ->
                        FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(l, maxLines = 1) })
                    }
                }
            }
        }
        val q = searchKey(query)
        val all = quran?.surahs.orEmpty().filter { s ->
            (q.isEmpty() || searchKey(Mushaf.name(s.no)).contains(q) || s.no.toString() == query.trim()) &&
                when (filter) { 1 -> s.no in readSet; 2 -> s.no !in readSet; else -> true }
        }
        if (section != 1) Unit
        else if (quran == null) item(span = { GridItemSpan(2) }) { Text("Yükleniyor...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        else if (all.isEmpty()) item(span = { GridItemSpan(2) }) {
            Text(if (filter == 1 && query.isBlank()) "Henüz okundu işaretlediğin sûre yok. Sûreyi açınca en üstteki \"Okudum\" düğmesine dokun." else "Sonuç yok.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (section == 1) items(all.size, span = { GridItemSpan(2) }) { i -> SurahRow(all[i], all[i].no in readSet) { openAt(all[i].no, 1) } }

        if (section == 3) item(span = { GridItemSpan(2) }) {
            GroupHeader("🤲", "Kur'an'daki dualar (${app.namaztakip.content.KuranDualari.list.size})", MaterialTheme.colorScheme.primary)
        }
        if (section == 3) items(app.namaztakip.content.KuranDualari.list.size) { i ->
            val d = app.namaztakip.content.KuranDualari.list[i]
            GridTile(d.title, d.where.substringBefore(" ·"), TilePalette.of(i + 5), height = 130.dp, top = { TileEmoji(d.emoji) }) { dua = i }
        }
        item(span = { GridItemSpan(2) }) {
            Text(
                "Arapça metin: Tanzil Projesi (Osmanî hat). Meal: ${quran?.meal?.title?.let { "Rowwad Tercüme Merkezi" } ?: "Rowwad Tercüme Merkezi"}, QuranEnc.com, sürüm ${quran?.meal?.version ?: "-"}; değiştirilmeden kullanılmıştır. Tilavet: Mişârî Râşid el-Afâsî. Sık okunan sûrelerin sesi uygulamadadır; diğerleri ilk dinlemede internetten indirilip telefona kaydedilir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    app.namaztakip.content.KuranDualari.list.getOrNull(dua)?.let { d -> DuaSheet(d) { dua = -1 } }
    if (planDialog) HatimPlanDialog(onDismiss = { planDialog = false; tick++ })
    juzDlg?.let { (j, p1, p2) ->
        JuzDialog(j, p1, p2,
            onRead = { page -> juzDlg = null; Mushaf.firstAyahOfPage(page)?.let { (s, a) -> openAt(s, a) } },
            onDismiss = { juzDlg = null; tick++ })
    }
}

@Composable
private fun SurahRow(s: FSurah, read: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(if (read) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Text(if (read) "✓" else "${s.no}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (read) Color.White else MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(Mushaf.name(s.no), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text((if (read) "${s.no}. sûre · okundu · " else "") + "${if (s.type == "Meccan") "Mekkî" else "Medenî"} · ${s.ayahs.size} ayet · sayfa ${s.ayahs.first().p}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(s.ar.removePrefix("سُورَةُ ").trim(), fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun HatimPlanDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var sel by remember { mutableIntStateOf(Hatim.targetDays(context).takeIf { it > 0 } ?: 30) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hatim planı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Kaç günde hatmetmek istersin? Her gün okuman gereken sayfa sayısını hesaplarım.")
                listOf(30, 60, 90, 180, 365).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { d -> FilterChip(selected = sel == d, onClick = { sel = d }, label = { Text("$d gün") }) }
                    }
                }
                val left = Mushaf.PAGES - Hatim.count(context)
                Text("Kalan $left sayfa → günde yaklaşık ${(left + sel - 1) / sel} sayfa", fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { Hatim.reset(context); onDismiss() }) { Text("Hatmi sıfırla, baştan başla") }
            }
        },
        confirmButton = { Button(onClick = { Hatim.setTarget(context, sel); onDismiss() }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}

private enum class View(val label: String) { ALL("Hepsi"), AR("Arapça"), OKUNUS("Okunuş"), MEAL("Meal") }

private object ReaderPrefs {
    private fun p(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE)
    fun arSize(c: Context) = p(c).getInt("ar_size", 28)
    fun setArSize(c: Context, v: Int) = p(c).edit().putInt("ar_size", v.coerceIn(20, 48)).apply()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MushafReader(args: ReadArgs, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val quran by produceState(Mushaf.cached(), Unit) { value = Mushaf.load(context) }
    val surah = quran?.surahs?.getOrNull(args.surah - 1)
    val fav = Sureler.list.firstOrNull { it.no == args.fav }
    val to = if (args.to <= 0) surah?.ayahs?.size ?: 0 else args.to
    val ayahs = surah?.ayahs?.filter { it.n in args.from..to }.orEmpty()
    val title = fav?.name ?: Mushaf.name(args.surah)
    var view by rememberSaveable { mutableStateOf(View.ALL) }
    var arSize by remember { mutableIntStateOf(ReaderPrefs.arSize(context)) }
    var playing by remember { mutableStateOf(false) }
    var loadingAudio by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(Int.MIN_VALUE) }
    var repeat by remember { mutableStateOf(false) }
    var pagesTick by remember { mutableIntStateOf(0) }
    val player = remember { arrayOfNulls<MediaPlayer>(1) }
    val listState = rememberLazyListState()
    val withBesmele = args.from == 1 && args.surah != 1 && args.surah != 9
    val headerItems = 2 + (if (withBesmele) 1 else 0) + (if (surah != null && args.from == 1) 1 else 0)
    val playSession = remember { intArrayOf(0) }

    fun okunusOf(i: Int, a: app.namaztakip.content.FAyah) = fav?.okunus?.getOrNull(i) ?: Mushaf.okunus(a.ok)

    fun stop() { playSession[0]++; player[0]?.release(); player[0] = null; playing = false; loadingAudio = false; current = Int.MIN_VALUE }
    fun play(idx: Int) {
        player[0]?.release(); player[0] = null
        if (idx >= ayahs.size) { if (repeat) play(if (withBesmele) -1 else 0) else stop(); return }
        val session = ++playSession[0]
        current = idx; playing = true
        val a = if (idx >= 0) ayahs[idx] else null
        val asset = if (idx == -1) "quran/audio/1_1.mp3" else QuranAudio.asset(context, args.surah, a!!.n)
        fun start(mp: MediaPlayer?) {
            if (session != playSession[0]) { mp?.release(); return }
            if (mp == null) {
                android.widget.Toast.makeText(context, "Ses indirilemedi. İnternet bağlantını kontrol et.", android.widget.Toast.LENGTH_SHORT).show()
                stop(); return
            }
            mp.setOnCompletionListener { play(idx + 1) }
            mp.start(); player[0] = mp
            Hatim.saveLast(context, args.surah, a?.n ?: args.from)
            // sıradakini önceden indir
            ayahs.getOrNull(idx + 1)?.let { nx -> if (QuranAudio.asset(context, args.surah, nx.n) == null) scope.launch { QuranAudio.download(context, nx.g) } }
        }
        if (asset != null) {
            start(runCatching { MediaPlayer().apply { context.assets.openFd(asset).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }; prepare() } }.getOrNull())
        } else {
            loadingAudio = true
            scope.launch {
                fun prep(f: java.io.File?) = f?.let { runCatching { MediaPlayer().apply { setDataSource(it.absolutePath); prepare() } }.getOrNull() }
                var mp = prep(QuranAudio.download(context, a!!.g))
                if (mp == null) { QuranAudio.cachedFile(context, a.g)?.delete(); mp = prep(QuranAudio.download(context, a.g)) }
                loadingAudio = false
                start(mp)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            playSession[0]++; player[0]?.release(); player[0] = null
            val first = listState.firstVisibleItemIndex - headerItems
            ayahs.getOrNull(first.coerceAtLeast(0))?.let { Hatim.saveLast(context, args.surah, it.n) }
        }
    }
    LaunchedEffect(current) { if (current >= -1) listState.animateScrollToItem((current + headerItems).coerceAtLeast(0)) }
    LaunchedEffect(ayahs.size) {
        if (ayahs.isNotEmpty() && args.start > args.from) {
            val i = ayahs.indexOfFirst { it.n == args.start }
            if (i >= 0) listState.scrollToItem(i + headerItems)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { stop(); onBack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
            TextButton(onClick = { arSize -= 2; ReaderPrefs.setArSize(context, arSize); arSize = ReaderPrefs.arSize(context) }) { Text("A−") }
            TextButton(onClick = { arSize += 2; ReaderPrefs.setArSize(context, arSize); arSize = ReaderPrefs.arSize(context) }) { Text("A+", fontWeight = FontWeight.Bold) }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22)))).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(surah?.ar ?: "", color = Color.White, fontSize = 30.sp)
                    Text(if (fav != null) "${fav.name} · ${fav.meaning}" else "${Mushaf.name(args.surah)} Sûresi", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${args.surah}. sûre · ${if (surah?.type == "Meccan") "Mekkî" else "Medenî"} · ${ayahs.size} ayet" + (ayahs.firstOrNull()?.let { " · sayfa ${it.p}, ${it.j}. cüz" } ?: ""),
                        color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (surah != null && args.from == 1) item {
                var sRead by remember(surah.no) { mutableStateOf(Hatim.isSurahRead(context, surah.no)) }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(if (sRead) Color(0xFF2E7D32).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(if (sRead) "✓ Bu sûreyi okudun" else "Bu sûreyi okudun mu?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(if (sRead) (Hatim.surahDate(context, surah.no)?.let { "İşaretlendi: $it" } ?: "Okuduklarım listesinde") else "İşaretle, \"Okuduklarım\" listesine geçsin",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (sRead) OutlinedButton(onClick = { sRead = false; Hatim.markSurah(context, surah, false); pagesTick++ }) { Text("Geri al") }
                    else Button(onClick = {
                        sRead = true; Hatim.markSurah(context, surah, true); pagesTick++
                        android.widget.Toast.makeText(context, "${Mushaf.name(surah.no)} okundu · ${Hatim.readSurahs(context).size}/114", android.widget.Toast.LENGTH_SHORT).show()
                    }) { Text("✓ Okudum") }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    View.entries.forEach { v -> FilterChip(selected = view == v, onClick = { view = v }, label = { Text(v.label) }) }
                }
            }
            if (withBesmele) item {
                AyahCard("B", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", Sureler.BESMELE, "Rahmân ve Rahîm olan Allah'ın adıyla.", null, view, arSize, current == -1) { play(-1) }
            }
            itemsIndexed(ayahs) { i, a ->
                pagesTick.let { }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AyahCard("${a.n}", a.ar, okunusOf(i, a), a.tr, a.fn, view, arSize, current == i) { play(i) }
                    val next = ayahs.getOrNull(i + 1) ?: surah?.ayahs?.getOrNull(a.n) ?: quran?.surahs?.getOrNull(args.surah)?.ayahs?.firstOrNull()
                    if (next == null || next.p != a.p) PageEnd(a.p) { pagesTick++ }
                }
            }
            if (args.to <= 0 && args.surah < 114) item {
                OutlinedButton(onClick = { stop(); onBack() }, modifier = Modifier.fillMaxWidth()) { Text("Sûre bitti · listeye dön") }
            }
            item {
                Text(
                    "Meal: Rowwad Tercüme Merkezi (QuranEnc.com), değiştirilmeden. Okunuş yaklaşık Türkçe telaffuzdur; doğru okuyuş için bir hocadan öğrenmen tavsiye edilir.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 6.dp) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                        .clickable { if (playing) stop() else play(if (withBesmele) -1 else 0) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (playing) Box(Modifier.size(18.dp).background(MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(3.dp)))
                    else Icon(Icons.Default.PlayArrow, contentDescription = "Dinle", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (loadingAudio) "Ses indiriliyor..." else if (playing) "Dinleniyor" else "Dinle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            !playing -> "Mişârî Râşid el-Afâsî · bir ayete dokunarak oradan başlat"
                            current == -1 -> "Besmele"
                            else -> "${ayahs.getOrNull(current)?.n ?: ""}. ayet"
                        },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilterChip(selected = repeat, onClick = { repeat = !repeat }, label = { Text("Tekrarla") })
            }
        }
    }
}

@Composable
private fun PageEnd(page: Int, onChange: () -> Unit) {
    val context = LocalContext.current
    var read by remember(page) { mutableStateOf(Hatim.isRead(context, page)) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("📄 Sayfa $page sonu", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        FilterChip(selected = read, onClick = {
            read = !read; Hatim.markPage(context, page, read); onChange()
            if (read) android.widget.Toast.makeText(context, "Sayfa $page okundu · bugün ${Hatim.todayCount(context)} sayfa", android.widget.Toast.LENGTH_SHORT).show()
        }, label = { Text(if (read) "✓ Okudum" else "Okudum") })
    }
}

@Composable
private fun AyahCard(label: String, ar: String, okunus: String, meal: String, footnote: String?, view: View, arSize: Int, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    var showFn by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
            .border(if (active) 2.dp else 0.dp, if (active) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
            .clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text(label, color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            if (active) Text("▶ okunuyor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (ar.isNotEmpty() && (view == View.ALL || view == View.AR)) {
            Text(
                ar, fontSize = arSize.sp, lineHeight = (arSize * 1.85f).sp, textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        val k = arSize / 28f
        if (okunus.isNotEmpty() && (view == View.ALL || view == View.OKUNUS)) {
            Text(okunus, fontSize = (16 * k).sp, lineHeight = (24 * k).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
        if (meal.isNotEmpty() && (view == View.ALL || view == View.MEAL)) {
            Text(meal, fontSize = (15 * k).sp, lineHeight = (22 * k).sp, fontStyle = FontStyle.Italic)
            if (!footnote.isNullOrBlank()) {
                Text(if (showFn) footnote else "Dipnotu göster", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { showFn = !showFn })
            }
        }
    }
}

/** Yâsîn-i Şerîf için öne çıkan kart (Kur'an sekmesi ve Dualar'da en üstte). */
@Composable
fun YasinCard(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF7A4F1F), Color(0xFF3A2410))))
            .clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("يس", color = Color(0xFFF2C45A), fontSize = 34.sp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text("Yâsîn-i Şerîf", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("36. sûre · 83 ayet · Arapça, okunuş, meal ve hâfız sesi", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = Color.White, fontSize = 30.sp)
    }
}

/** Kur'an sekmesi dışından Yâsîn'i açar. */
@Composable
fun YasinReader(onBack: () -> Unit) = MushafReader(ReadArgs(36, 1, 0, 1, 0), onBack)

/** Aramada şapka, kesme ve büyük/küçük harf farkını yok sayar: "yasin" → Yâsîn, "mulk" → Mülk. */
internal fun searchKey(s: String): String {
    val m = mapOf('â' to 'a', 'î' to 'i', 'û' to 'u', 'ı' to 'i', 'ü' to 'u', 'ö' to 'o', 'ş' to 's', 'ç' to 'c', 'ğ' to 'g', 'İ' to 'i', 'Â' to 'a', 'Î' to 'i', 'Û' to 'u')
    return s.lowercase(java.util.Locale.forLanguageTag("tr")).map { m[it] ?: it }.filter { it.isLetterOrDigit() }.joinToString("")
}

@Composable
private fun JuzDialog(j: Int, p1: Int, p2: Int, onRead: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val saved = Hatim.juzPage(context, j)
    var text by remember { mutableStateOf(if (saved in p1..p2) saved.toString() else "") }
    val page = text.toIntOrNull()
    val valid = page != null && page in p1..p2
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$j. Cüz · sayfa $p1–$p2") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hangi sayfaya kadar okudun? Yazdığın sayfa ve öncesi okundu sayılır, hatim ilerlemen de buna göre güncellenir.",
                    style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    text, { v -> text = v.filter { it.isDigit() }.take(3) },
                    label = { Text("Kaldığım sayfa ($p1–$p2)") }, singleLine = true,
                    isError = text.isNotEmpty() && !valid,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (valid) Text("${page!! - p1 + 1} / ${p2 - p1 + 1} sayfa okunmuş olacak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { Hatim.setJuzPage(context, j, p1, p2, p2); onDismiss() }) { Text("✓ Cüzü bitirdim") }
                    TextButton(onClick = { Hatim.setJuzPage(context, j, p1, p2, 0); onDismiss() }) { Text("Sıfırla") }
                }
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                Hatim.setJuzPage(context, j, p1, p2, page!!)
                android.widget.Toast.makeText(context, "$j. cüz: sayfa $page kaydedildi", android.widget.Toast.LENGTH_SHORT).show()
                onDismiss()
            }) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = {
                val start = if (saved in p1 until p2) saved + 1 else if (saved == p2) p1 else p1
                onRead(start)
            }) { Text(if (saved in p1 until p2) "Devam et (s. ${saved + 1})" else "Okumaya başla") }
        },
    )
}
