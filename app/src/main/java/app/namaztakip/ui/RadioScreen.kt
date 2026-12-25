package app.namaztakip.ui

import android.content.ComponentName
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import app.namaztakip.media.PlaybackService
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class Radio(val id: Int, val name: String, val url: String)

/** mp3quran.net radyo listesi (derleme sırasında uygulamaya gömülür). */
object Radios {
    private var cache: List<Radio>? = null

    /** Öne çıkanlar: Türkiye'de en çok dinlenen kâriler. */
    private val featuredKeys = listOf("alafasi", "afasy", "abdulbasit", "abdul basit", "minshawi", "husary", "hussary", "ghamdi",
        "muaiqly", "maher", "sudais", "shuraim", "ajmy", "ajamy", "shatri", "dosari", "turk")

    fun load(context: android.content.Context): List<Radio> = cache ?: runCatching {
        val text = context.assets.open("radios_en.json").bufferedReader().use { it.readText() }
        Json.parseToJsonElement(text).jsonArray.mapNotNull { e ->
            val o = e.jsonObject
            val url = o["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            Radio(o["id"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0, o["name"]?.jsonPrimitive?.content?.trim() ?: "Radyo",
                url.replace("http://", "https://"))
        }.let { list ->
            // "Radio " önekini kaldır, aynı kârînin farklı yayınlarını numarala
            val seen = HashMap<String, Int>()
            list.map { r ->
                val base = r.name.removePrefix("Radio ").replace(Regex("\\s+"), " ").trim()
                val n = (seen[base] ?: 0) + 1
                seen[base] = n
                r.copy(name = if (n == 1) base else "$base · Yayın $n")
            }
        }
    }.getOrDefault(emptyList()).also { cache = it }

    fun isFeatured(r: Radio) = featuredKeys.any { r.name.lowercase().contains(it) }
}

@Composable
fun RadioScreen() {
    val context = LocalContext.current
    val radios = remember { Radios.load(context) }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var playingUrl by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                isPlaying = player.isPlaying
                buffering = player.playbackState == Player.STATE_BUFFERING
                playingUrl = player.currentMediaItem?.mediaId
            }
        }
        future.addListener({
            runCatching { future.get() }.getOrNull()?.let { c ->
                controller = c; c.addListener(listener)
                isPlaying = c.isPlaying; playingUrl = c.currentMediaItem?.mediaId
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(context))
        onDispose { controller?.removeListener(listener); MediaController.releaseFuture(future) }
    }

    fun play(r: Radio) {
        val c = controller ?: return
        if (playingUrl == r.url) {
            if (c.isPlaying) c.pause() else c.play()
            return
        }
        c.setMediaItem(
            MediaItem.Builder().setMediaId(r.url).setUri(r.url)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(r.name).setArtist("Kur'an Radyosu · Salahly").build())
                .build()
        )
        c.prepare(); c.play()
    }

    val list = radios.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
    val featured = list.filter(Radios::isFeatured)
    val others = list.filterNot(Radios::isFeatured)
    val current = radios.firstOrNull { it.url == playingUrl }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0F5C45), Color(0xFF083A2C)))).padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (current != null) "Şu an çalıyor" else "Kur'an Radyosu", color = Color(0xFFF3DDA0), style = MaterialTheme.typography.labelLarge)
                        Text(current?.name ?: "Bir yayın seç", color = Color.White, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("Uygulama kapalıyken de çalmaya devam eder.", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                    if (current != null) {
                        FilledIconButton(onClick = { current.let(::play) }, modifier = Modifier.size(60.dp)) {
                            if (buffering) CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 3.dp)
                            else Text(if (isPlaying) "❚❚" else "▶", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    } else Text("📻", fontSize = 44.sp)
                }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, label = { Text("Kâri ara (ör. Alafasy, Abdulbasit)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
        }
        if (radios.isEmpty()) item { Text("Radyo listesi yüklenemedi.", color = MaterialTheme.colorScheme.error) }
        if (featured.isNotEmpty()) item { SectionHeader("Öne çıkanlar") }
        items(featured, key = { "f" + it.id }) { r -> RadioRow(r, r.url == playingUrl, isPlaying, buffering) { play(r) } }
        if (others.isNotEmpty()) item { SectionHeader("Tüm yayınlar (${others.size})") }
        items(others, key = { "o" + it.id }) { r -> RadioRow(r, r.url == playingUrl, isPlaying, buffering) { play(r) } }
        item {
            Text("Yayınlar mp3quran.net tarafından sağlanır. İnternet bağlantısı gerekir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RadioRow(r: Radio, selected: Boolean, playing: Boolean, buffering: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(if (selected) cs.primaryContainer else cs.surfaceContainer)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(if (selected) cs.primary else cs.surfaceVariant), contentAlignment = Alignment.Center) {
            if (selected && buffering) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = cs.onPrimary)
            else Text(if (selected && playing) "❚❚" else "▶", color = if (selected) cs.onPrimary else cs.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Text(r.name, style = MaterialTheme.typography.bodyLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    }
}
