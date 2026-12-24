package app.namaztakip.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FilterChip
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.Mosque
import app.namaztakip.content.Mosques
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal const val UA = "Salahly/0.8 (Android prayer app; open source)"

/** Vikipedi özet servisinden caminin serbest lisanslı fotoğraf adresini bulur, cihazda önbellekler. */
internal suspend fun photoUrl(context: Context, m: Mosque): String? {
    val prefs = context.getSharedPreferences("mosque_photos", Context.MODE_PRIVATE)
    prefs.getString(m.wiki, null)?.let { return it.ifEmpty { null } }
    return withContext(Dispatchers.IO) {
        runCatching {
            val title = URLEncoder.encode(m.wiki, "UTF-8").replace("+", "_")
            val conn = URL("https://en.wikipedia.org/api/rest_v1/page/summary/$title").openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", UA)
            conn.connectTimeout = 15_000
            conn.readTimeout = 15_000
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = Json.parseToJsonElement(body).jsonObject
            val thumb = (json["thumbnail"] as? JsonObject)?.get("source")?.jsonPrimitive?.content
            val original = (json["originalimage"] as? JsonObject)?.get("source")?.jsonPrimitive?.content
            // Küçük resmi 1024 piksel genişliğe büyüt (orijinal dosyalar çok büyük olabilir).
            val url = thumb?.replace(Regex("/\\d+px-"), "/1024px-") ?: original
            prefs.edit().putString(m.wiki, url ?: "").apply()
            url
        }.getOrNull()
    }
}

private var bundled: Set<String>? = null

/** Önce uygulamaya gömülü fotoğraf, yoksa (internet varsa) Vikipedi. */
internal suspend fun mosquePhoto(context: Context, m: Mosque): String? {
    val set = bundled ?: withContext(Dispatchers.IO) {
        runCatching { context.assets.list("mosques")?.toSet() }.getOrNull() ?: emptySet()
    }.also { bundled = it }
    val file = Mosques.asset(m).substringAfter("mosques/")
    return if (file in set) "file:///android_asset/" + Mosques.asset(m) else photoUrl(context, m)
}

@Composable
internal fun MosquePhoto(m: Mosque, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var url by remember(m) { mutableStateOf<String?>(null) }
    var loaded by remember(m) { mutableStateOf(false) }
    LaunchedEffect(m) {
        url = mosquePhoto(context, m)
        loaded = true
    }
    val placeholder = @Composable {
        Box(
            Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF7A3E6E), Color(0xFF1B6B4F)))),
            contentAlignment = Alignment.Center,
        ) { Text(if (loaded) "🕌" else "", fontSize = 40.sp, color = Color.White) }
    }
    Box(modifier) {
        val u = url
        if (u == null) placeholder() else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context).data(u).addHeader("User-Agent", UA).crossfade(true).build(),
                contentDescription = m.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { placeholder() },
                error = { placeholder() },
            )
        }
    }
}

private enum class MosqueFilter(val label: String) { ALL("Tümü"), TR("Türkiye"), HARAM("Haremeyn ve Kudüs"), WORLD("Dünya") }

/** Camiler: fotoğraflı 2'li ızgara galeri, dokununca ayrıntı. */
@Composable
fun MosqueScreen() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    var filter by rememberSaveable { mutableStateOf(MosqueFilter.ALL) }
    if (open >= 0) {
        BackHandler { open = -1 }
        MosqueDetail(open) { open = it }
        return
    }
    val today = remember { Mosques.forDate() }
    val holy = setOf("Mekke", "Medine", "Kudüs")
    val list = Mosques.list.filter {
        when (filter) {
            MosqueFilter.ALL -> true
            MosqueFilter.TR -> it.country == "Türkiye"
            MosqueFilter.HARAM -> it.city in holy
            MosqueFilter.WORLD -> it.country != "Türkiye" && it.city !in holy
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (filter == MosqueFilter.ALL) item(span = { GridItemSpan(2) }) {
            MosqueCard(today, label = "Günün camii", height = 220.dp) { open = Mosques.list.indexOf(today) }
        }
        item(span = { GridItemSpan(2) }) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MosqueFilter.entries.forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.label) })
                }
            }
        }
        items(list, key = { it.wiki }) { m ->
            MosqueCard(m, label = null, height = 190.dp) { open = Mosques.list.indexOf(m) }
        }
        item(span = { GridItemSpan(2) }) {
            Text(
                "${Mosques.list.size} cami. Fotoğraflar Wikimedia Commons'tan (serbest lisanslı).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MosqueCard(m: Mosque, label: String?, height: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick)) {
        MosquePhoto(m, Modifier.fillMaxSize())
        Box(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                .padding(12.dp),
        ) {
            Column {
                label?.let { Text(it, color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge) }
                Text(m.name, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
                Text("${m.city} · ${m.year.substringBefore(" (").substringBefore(",")}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}

@Composable
private fun MosqueDetail(index: Int, onIndex: (Int) -> Unit) {
    val context = LocalContext.current
    val m = Mosques.list[index]

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(28.dp))) {
            MosquePhoto(m, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                    .padding(16.dp),
            ) {
                Column {
                    Text("Cami ${index + 1}/${Mosques.list.size}", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                    Text(m.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${m.city}, ${m.country}", color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        Card(shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Yapım", m.year)
                m.architect?.let { InfoRow("Mimar", it) }
                Regex("\\b(\\d{3,4})\\b").find(m.year)?.groupValues?.get(1)?.toIntOrNull()
                    ?.takeIf { it in 600..java.time.LocalDate.now().year }
                    ?.let { y -> InfoRow("Yaşı", "Yaklaşık ${java.time.LocalDate.now().year - y} yıllık") }
                InfoRow("Konum", "${m.city}, ${m.country}")
                Spacer(Modifier.height(4.dp))
                Text(m.info, style = MaterialTheme.typography.bodyLarge)
            }
        }

        Button(
            onClick = {
                val uri = Uri.parse("geo:${m.lat},${m.lng}?q=${m.lat},${m.lng}(${Uri.encode(m.name)})")
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Spacer(Modifier.padding(4.dp))
            Text("Haritada göster")
        }
        OutlinedButton(
            onClick = {
                val uri = Uri.parse("https://tr.wikipedia.org/w/index.php?search=" + Uri.encode(m.name))
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Vikipedi'de daha fazlasını oku") }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onIndex((index - 1 + Mosques.list.size) % Mosques.list.size) }, modifier = Modifier.weight(1f)) {
                Text("‹ Önceki")
            }
            OutlinedButton(onClick = { onIndex((index + 1) % Mosques.list.size) }, modifier = Modifier.weight(1f)) {
                Text("Sonraki ›")
            }
        }
        Text(
            "Fotoğraf: Wikimedia Commons (serbest lisanslı).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(label, modifier = Modifier.weight(0.35f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(0.65f), fontWeight = FontWeight.SemiBold)
    }
}
