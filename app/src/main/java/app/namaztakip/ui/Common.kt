package app.namaztakip.ui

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
fun ScreenTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.statusBarsPadding().padding(top = 8.dp, bottom = 4.dp),
    )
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
fun DetailSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 28.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
