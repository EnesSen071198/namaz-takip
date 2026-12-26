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
import app.namaztakip.content.SureInfo
import app.namaztakip.content.Sureler
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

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

@Serializable private data class AyahJson(val n: Int, val ar: String, val tr: String)
@Serializable private data class SurahJson(val no: Int, val arabic: String, val ayahs: List<AyahJson>)

private var cache: Map<Int, SurahJson>? = null
private fun load(context: Context): Map<Int, SurahJson> = cache ?: runCatching {
    val text = context.assets.open("quran/surahs.json").bufferedReader().use { it.readText() }
    Json { ignoreUnknownKeys = true }.decodeFromString<List<SurahJson>>(text.replace("\uFEFF", ""))
        .map { s ->
            // Fâtiha dışındaki surelerin ilk ayetindeki besmeleyi ayır (besmele ayrı kartta gösteriliyor).
            if (s.no == 1) s else s.copy(ayahs = s.ayahs.map { a ->
                val w = a.ar.split(" ")
                if (a.n == 1 && w.size > 4 && w[0].startsWith("بِسْمِ")) a.copy(ar = w.drop(4).joinToString(" ")) else a
            })
        }.associateBy { it.no }
}.getOrDefault(emptyMap()).also { if (it.isNotEmpty()) cache = it }

@Composable
fun QuranScreen() {
    val context = LocalContext.current
    val data = remember { load(context) }
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    var dua by rememberSaveable { mutableStateOf(-1) }
    open?.let { no ->
        BackHandler { open = null }
        SureDetail(Sureler.list.first { it.no == no }, data[no]) { open = null }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) { ScreenTitle("Kur'an-ı Kerim", subtitle = "Oku, dinle, anla", emoji = "📖") }
        item(span = { GridItemSpan(2) }) {
            Text(
                "Sık okunan sureler: Arapça metin, Türkçe okunuş ve Diyanet meali. \"Dinle\" ile Mişârî Râşid el-Afâsî tilavetinden ayet ayet takip edebilirsin.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(Sureler.list.size) { i ->
            val s = Sureler.list[i]
            val ayahCount = s.okunus.size
            GridTile(
                title = s.name,
                subtitle = "${s.meaning} · $ayahCount ayet",
                colors = TilePalette.of(i),
                height = 140.dp,
                badge = s.no.toString(),
                top = { Text(data[s.no]?.arabic?.removePrefix("سُورَةُ ")?.trim() ?: "", color = Color.White, fontSize = 22.sp) },
            ) { open = s.no }
        }
        item(span = { GridItemSpan(2) }) {
            GroupHeader("🤲", "Kur'an'daki dualar (${app.namaztakip.content.KuranDualari.list.size})", MaterialTheme.colorScheme.primary)
        }
        items(app.namaztakip.content.KuranDualari.list.size) { i ->
            val d = app.namaztakip.content.KuranDualari.list[i]
            GridTile(d.title, d.where.substringBefore(" ·"), TilePalette.of(i + 5), height = 130.dp, top = { TileEmoji(d.emoji) }) { dua = i }
        }
    }
    app.namaztakip.content.KuranDualari.list.getOrNull(dua)?.let { d -> DuaSheet(d) { dua = -1 } }
}

private enum class View(val label: String) { ALL("Hepsi"), AR("Arapça"), OKUNUS("Okunuş"), MEAL("Meal") }

@Composable
private fun SureDetail(info: SureInfo, data: SurahJson?, onBack: () -> Unit) {
    val context = LocalContext.current
    var view by rememberSaveable { mutableStateOf(View.ALL) }
    var playing by remember { mutableStateOf(false) }
    // -1: besmele, 0..n-1: ayet indeksi
    var current by remember { mutableIntStateOf(Int.MIN_VALUE) }
    var repeat by remember { mutableStateOf(false) }
    val player = remember { arrayOfNulls<MediaPlayer>(1) }
    val listState = rememberLazyListState()
    val count = info.okunus.size
    val withBesmele = info.no != 1 && info.no != 9

    fun stop() { player[0]?.release(); player[0] = null; playing = false; current = Int.MIN_VALUE }
    fun play(idx: Int) {
        player[0]?.release(); player[0] = null
        if (idx >= count) { if (repeat) play(if (withBesmele) -1 else 0) else stop(); return }
        val file = if (idx == -1) "quran/audio/1_1.mp3" else "quran/audio/${info.no}_${idx + 1}.mp3"
        val mp = runCatching {
            MediaPlayer().apply {
                context.assets.openFd(file).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                setOnCompletionListener { play(idx + 1) }
                prepare(); start()
            }
        }.getOrNull()
        if (mp == null) { stop(); return }
        player[0] = mp; current = idx; playing = true
    }
    DisposableEffect(Unit) { onDispose { player[0]?.release(); player[0] = null } }
    LaunchedEffect(current) {
        if (current >= -1) listState.animateScrollToItem((current + 2).coerceAtLeast(0))
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { stop(); onBack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") }
            Text("${info.name} Suresi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
                    Text(data?.arabic ?: "", color = Color.White, fontSize = 30.sp)
                    Text("${info.name} · ${info.meaning}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${info.no}. sure · $count ayet", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    View.entries.forEach { v -> FilterChip(selected = view == v, onClick = { view = v }, label = { Text(v.label) }) }
                }
            }
            if (withBesmele) item {
                AyahCard(-1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", Sureler.BESMELE, "Rahmân ve Rahîm olan Allah'ın adıyla.", view, current == -1) { play(-1) }
            }
            itemsIndexed(info.okunus) { i, ok ->
                val a = data?.ayahs?.getOrNull(i)
                AyahCard(i, a?.ar ?: "", ok, a?.tr ?: "", view, current == i) { play(i) }
            }
            item {
                Text(
                    "Arapça metin ve meal: Diyanet İşleri Başkanlığı meali (alquran.cloud). Okunuş yaklaşık Türkçe telaffuzdur; doğru okuyuş için bir hocadan öğrenmen tavsiye edilir.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Dinle çubuğu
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
                    Text(if (playing) "Dinleniyor" else "Dinle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            !playing -> "Mişârî Râşid el-Afâsî · bir ayete dokunarak oradan başlat"
                            current == -1 -> "Besmele"
                            else -> "${current + 1}. ayet / $count"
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
private fun AyahCard(index: Int, ar: String, okunus: String, meal: String, view: View, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
            .border(if (active) 2.dp else 0.dp, if (active) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
            .clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (index < 0) "B" else "${index + 1}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            if (active) Text("▶ okunuyor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (ar.isNotEmpty() && (view == View.ALL || view == View.AR)) {
            Text(
                ar, fontSize = 28.sp, lineHeight = 52.sp, textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (view == View.ALL || view == View.OKUNUS) {
            Text(okunus, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
        if (meal.isNotEmpty() && (view == View.ALL || view == View.MEAL)) {
            Text(meal, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
        }
    }
}

