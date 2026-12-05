package app.namaztakip.ui

import android.content.Context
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

internal const val UA = "Salahly/0.4 (Android prayer app; open source)"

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

@Composable
fun MosqueScreen() {
    val context = LocalContext.current
    val todayIndex = remember { Mosques.list.indexOf(Mosques.forDate()) }
    var index by rememberSaveable { mutableIntStateOf(todayIndex) }
    val m = Mosques.list[index]
    var url by remember(m) { mutableStateOf<String?>(null) }
    var loaded by remember(m) { mutableStateOf(false) }
    LaunchedEffect(m) {
        url = photoUrl(context, m)
        loaded = true
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val placeholder = @Composable {
            Box(
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF7A3E6E), Color(0xFF1B6B4F)))),
                contentAlignment = Alignment.Center,
            ) { Text(if (loaded && url == null) "🕌" else "…", fontSize = 56.sp, color = Color.White) }
        }
        Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(28.dp))) {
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
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                    .padding(16.dp),
            ) {
                Column {
                    Text(if (index == todayIndex) "Günün camii" else "Cami ${index + 1}/${Mosques.list.size}", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                    Text(m.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${m.city}, ${m.country}", color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        Card(shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Yapım", m.year)
                m.architect?.let { InfoRow("Mimar", it) }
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { index = (index - 1 + Mosques.list.size) % Mosques.list.size }, modifier = Modifier.weight(1f)) {
                Text("‹ Önceki")
            }
            OutlinedButton(onClick = { index = (index + 1) % Mosques.list.size }, modifier = Modifier.weight(1f)) {
                Text("Sonraki ›")
            }
        }
        Text(
            "Fotoğraflar Wikimedia Commons'tan (serbest lisanslı) internet varken yüklenir.",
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
