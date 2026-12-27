package app.namaztakip.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.data.LocationFinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private data class NearMosque(val name: String, val lat: Double, val lon: Double, val meters: Int)

/** OpenStreetMap'ten yakındaki camileri bulur (Overpass API). */
private suspend fun findMosques(lat: Double, lon: Double, radius: Int): List<NearMosque>? = withContext(Dispatchers.IO) {
    val q = "[out:json][timeout:25];(node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radius,$lat,$lon);" +
        "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radius,$lat,$lon););out center 80;"
    for (host in listOf("https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter")) {
        val res = runCatching {
            val con = URL(host).openConnection() as HttpURLConnection
            con.connectTimeout = 15000; con.readTimeout = 30000
            con.requestMethod = "POST"; con.doOutput = true
            con.setRequestProperty("User-Agent", "Salahly (Android)")
            con.outputStream.use { it.write(("data=" + URLEncoder.encode(q, "UTF-8")).toByteArray()) }
            val text = con.inputStream.bufferedReader().use { it.readText() }
            Json.parseToJsonElement(text).jsonObject["elements"]!!.jsonArray.mapNotNull { e ->
                val o = e.jsonObject
                val c = o["center"]?.jsonObject
                val la = (o["lat"] ?: c?.get("lat"))?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                val lo = (o["lon"] ?: c?.get("lon"))?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                val tags = o["tags"]?.jsonObject
                val name = listOf("name:tr", "name").firstNotNullOfOrNull { tags?.get(it)?.jsonPrimitive?.content } ?: "İsimsiz cami / mescit"
                val d = FloatArray(1); android.location.Location.distanceBetween(lat, lon, la, lo, d)
                NearMosque(name, la, lo, d[0].toInt())
            }.sortedBy { it.meters }
        }.getOrNull()
        if (res != null) return@withContext res
    }
    null
}

@Composable
fun NearbyMosquesScreen() {
    val context = LocalContext.current
    var radius by remember { mutableIntStateOf(2000) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var list by remember { mutableStateOf<List<NearMosque>>(emptyList()) }
    var retry by remember { mutableIntStateOf(0) }
    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { retry++ }

    LaunchedEffect(radius, retry) {
        loading = true; error = null
        if (!Permissions.locationGranted(context)) {
            loading = false; error = "Yakındaki camileri bulmak için konum izni gerekiyor."
            if (retry == 0) permLauncher.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
            return@LaunchedEffect
        }
        val loc = LocationFinder.currentLocation(context)
        if (loc == null) { loading = false; error = "Konumun alınamadı. Telefonun konum servisinin açık olduğundan emin ol."; return@LaunchedEffect }
        val r = findMosques(loc.latitude, loc.longitude, radius)
        loading = false
        if (r == null) error = "Camiler yüklenemedi. İnternet bağlantını kontrol et." else list = r
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22)))).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("📍 Yakındaki camiler", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("En yakın camiler mesafeye göre sıralı. Birine dokun, yol tarifi açılsın.", color = Color.White.copy(alpha = 0.85f))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    listOf(1000 to "1 km", 2000 to "2 km", 5000 to "5 km", 10000 to "10 km").forEach { (r, l) ->
                        FilterChip(selected = radius == r, onClick = { radius = r }, label = { Text(l, color = Color.White) })
                    }
                }
            }
        }
        when {
            loading -> item {
                Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp)); Spacer(Modifier.width(12.dp)); Text("Camiler aranıyor...")
                }
            }
            error != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        if (!Permissions.locationGranted(context)) permLauncher.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION) else retry++
                    }) { Text(if (Permissions.locationGranted(context)) "Tekrar dene" else "Konum izni ver") }
                }
            }
            list.isEmpty() -> item { Text("Bu mesafede kayıtlı cami bulunamadı. Mesafeyi büyütmeyi dene.") }
            else -> items(list) { m ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable {
                            val u = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${m.lat},${m.lon}&travelmode=walking")
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, u)) }
                        }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { Text("🕌", fontSize = 22.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                        Text(
                            (if (m.meters < 1000) "${m.meters} m" else String.format(java.util.Locale.forLanguageTag("tr"), "%.1f km", m.meters / 1000f)) +
                                " · yürüyerek ~${(m.meters / 80).coerceAtLeast(1)} dk",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("Yol tarifi ›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item {
            OutlinedButton(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=cami"))) }
            }, modifier = Modifier.fillMaxWidth()) { Text("Harita uygulamasında göster") }
        }
        item {
            Text(
                "Veri: © OpenStreetMap katkıcıları. Konumun sadece cami aramak için OpenStreetMap sunucusuna gönderilir, hiçbir yerde saklanmaz. Kayıtlı olmayan camiler listede görünmeyebilir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
