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
            androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                EsmaFact("Ebced değeri", "${e.ebced}", Modifier.weight(1f))
                EsmaFact("Dua ederken", e.nida, Modifier.weight(1f))
            }
            Text(
                "Geleneksel olarak isim, ebced değeri kadar zikredilir. Örneğin \"${e.nida}\" ${e.ebced} kez. Bu bir gelenektir, dinî bir zorunluluk değildir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val ctx = androidx.compose.ui.platform.LocalContext.current
            androidx.compose.material3.OutlinedButton(onClick = {
                val send = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, "${e.name} (${e.arabic})\n${e.meaning}\n\nSalahly")
                ctx.startActivity(android.content.Intent.createChooser(send, "Paylaş"))
            }, modifier = Modifier.fillMaxWidth()) { Text("Paylaş") }
        }
    }
}

@Composable
private fun EsmaFact(label: String, value: String, modifier: Modifier) {
    androidx.compose.foundation.layout.Column(
        modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer).padding(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}
