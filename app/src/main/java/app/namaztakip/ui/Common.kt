package app.namaztakip.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScreenTitle(text: String, subtitle: String? = null, emoji: String? = null, onBack: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    val accent = app.namaztakip.ui.theme.LocalAccent.current
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp, bottom = 6.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            androidx.compose.material3.FilledTonalIconButton(onClick = onBack, modifier = Modifier.padding(end = 10.dp)) {
                Text("‹", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant) }
        }
        emoji?.let {
            androidx.compose.foundation.layout.Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(cs.primary, accent))),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) { Text(it, fontSize = 26.sp) }
        }
    }
}

/** Ayarlar gibi uzun sayfalarda bölüm başlığı: renkli simge + başlık. */
@Composable
fun GroupHeader(emoji: String, title: String, color: Color) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp, start = 2.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.16f)),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) { Text(emoji, fontSize = 16.sp) }
        androidx.compose.foundation.layout.Spacer(Modifier.size(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

/** Keşfet ızgaralarında kullanılan renkli dikdörtgen blok için paletler. */
object TilePalette {
    val all = listOf(
        listOf(0xFF1B6B4F, 0xFF0B2E22),
        listOf(0xFF2E5E8C, 0xFF16304A),
        listOf(0xFF7A3E6E, 0xFF3B1C35),
        listOf(0xFFC0563A, 0xFF6B2A18),
        listOf(0xFFB8860B, 0xFF6B4A0B),
        listOf(0xFF3F6E3A, 0xFF1D3A1A),
        listOf(0xFF5B4BA8, 0xFF2A2160),
        listOf(0xFF0E7C86, 0xFF07434A),
    ).map { p -> p.map { Color(it) } }

    fun of(i: Int) = all[Math.floorMod(i, all.size)]
}

/** 2'li ızgara için renkli dikdörtgen blok. */
@Composable
fun GridTile(
    title: String,
    subtitle: String?,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    height: Dp = 132.dp,
    badge: String? = null,
    top: (@Composable () -> Unit)? = null,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(Modifier.align(Alignment.TopStart)) { top?.invoke() }
        if (badge != null) {
            Text(
                badge,
                color = if (highlighted) Color(0xFF1B1B1B) else Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(50))
                    .background(if (highlighted) Color(0xFFF2C45A) else Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun TileEmoji(e: String) = Text(e, fontSize = 30.sp)

/** Bloğa dokununca açılan ayrıntı sayfası (alt sayfa). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    title: String,
    onDismiss: () -> Unit,
    colors: List<Color>? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // "🕌  Başlık" biçimindeki başlıkları simge ve yazı olarak ayır.
    val parts = title.split("  ", limit = 2)
    val emoji = if (parts.size == 2 && parts[0].length <= 8) parts[0] else null
    val name = if (emoji != null) parts[1] else title
    val cs = MaterialTheme.colorScheme
    val grad = colors ?: listOf(cs.primary, androidx.compose.ui.graphics.lerp(cs.primary, Color.Black, 0.45f))
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = cs.surface,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            // Başlık bandı
            Box(
                Modifier.fillMaxWidth().background(Brush.linearGradient(grad))
                    .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 22.dp),
            ) {
                Column {
                    Box(
                        Modifier.align(Alignment.CenterHorizontally).size(width = 40.dp, height = 4.dp)
                            .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.45f)),
                    )
                    Spacer(Modifier.height(16.dp))
                    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        if (emoji != null) {
                            Box(
                                Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) { Text(emoji, fontSize = 30.sp) }
                            Spacer(Modifier.size(14.dp))
                        }
                        Column {
                            Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f)) }
                        }
                    }
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { content() }
        }
    }
}

/** Ayrıntı sayfasında giriş metni: solunda renkli şerit olan vurgu kutusu. */
@Composable
fun InfoIntro(text: String, accent: Color = MaterialTheme.colorScheme.primary) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)
            .clip(RoundedCornerShape(18.dp)).background(accent.copy(alpha = 0.12f)),
    ) {
        Box(Modifier.width(5.dp).fillMaxHeight().background(accent))
        Text(text, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
    }
}

/** Ayrıntı sayfasında numaralı bilgi kartı. */
@Composable
fun InfoItemCard(no: Int, title: String, body: String, accent: Color = MaterialTheme.colorScheme.primary) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) { Text("$no", color = accent, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
