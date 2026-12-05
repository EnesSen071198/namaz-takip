package app.namaztakip.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.Esma
import app.namaztakip.content.EsmaulHusna
import app.namaztakip.data.LocationFinder

@Composable
fun EsmaHero(e: Esma, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22))))
            .padding(24.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Günün ismi · ${e.no}/99", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.size(8.dp))
            Text(e.arabic, color = Color.White, fontSize = 44.sp, textAlign = TextAlign.Center)
            Text(e.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(6.dp))
            Text(e.meaning, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun EsmaScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    val today = remember { EsmaulHusna.forDate() }
    val q = LocationFinder.norm(query)
    val list = EsmaulHusna.list.filter { q.isEmpty() || LocationFinder.norm(it.name).contains(q) || LocationFinder.norm(it.meaning).contains(q) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) { EsmaHero(today, Modifier.clickable { open = today.no }) }
        item(span = { GridItemSpan(2) }) {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                placeholder = { Text("İsim veya anlam ara") },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(list, key = { it.no }) { e ->
            GridTile(
                title = e.name,
                subtitle = e.meaning,
                colors = TilePalette.of(e.no),
                height = 150.dp,
                badge = e.no.toString(),
                highlighted = e.no == today.no,
                top = { Text(e.arabic, fontSize = 26.sp, color = Color.White) },
            ) { open = e.no }
        }
    }
    open?.let { no ->
        val e = EsmaulHusna.list.first { it.no == no }
        DetailSheet(e.name, onDismiss = { open = null }) {
            Text(e.arabic, fontSize = 48.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text("${e.no}. isim", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(e.meaning, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
