package app.namaztakip.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.EsmaulHusna
import app.namaztakip.content.Mosques

enum class ExploreSection(val title: String, val emoji: String, val colors: List<Long>) {
    RADYO("Kur'an Radyosu", "📻", listOf(0xFF0F5C45, 0xFF083A2C)),
    DUVAR("Duvar Kağıtları", "🖼️", listOf(0xFF23408E, 0xFF0A1A44)),
    ZIKIR("Zikirmatik", "📿", listOf(0xFF0E7C86, 0xFF07434A)),
    KERAHAT("Kerahat Vakitleri", "⛔", listOf(0xFFB3412F, 0xFF6B1F14)),
    ESMA("Esmâ-ül Hüsnâ", "✨", listOf(0xFF1B6B4F, 0xFF0B2E22)),
    NAFILE("Nafile Vakitleri", "🌅", listOf(0xFFB8860B, 0xFF6B4A0B)),
    DAILY("Ayet, Hadis, Dua", "📖", listOf(0xFF2E5E8C, 0xFF16304A)),
    MOSQUE("Camiler", "🕌", listOf(0xFF7A3E6E, 0xFF3B1C35)),
    QUIZ("Bilgi Yarışması", "🏆", listOf(0xFFC0563A, 0xFF6B2A18)),
    FIKIH("Namaz Rehberi", "🧎", listOf(0xFF3F6E3A, 0xFF1D3A1A)),
    DUALAR("Namaz Duaları", "🤲", listOf(0xFF2E5E8C, 0xFF16304A)),
    GUNLER("Dinî Günler", "📅", listOf(0xFF5B4BA8, 0xFF2A2160)),
    PEYGAMBER("Peygamberler", "🌟", listOf(0xFFB8860B, 0xFF6B4A0B)),
    HADIS("Kırk Hadis", "📜", listOf(0xFF7A3E6E, 0xFF3B1C35)),
}

@Composable
fun ExploreScreen(vm: MainViewModel) {
    val current by vm.exploreSection.collectAsState()
    fun close() { vm.exploreSection.value = null }
    if (current != null) {
        BackHandler { close() }
        val sec = current!!
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { close() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") }
                Text(sec.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.weight(1f)) {
                when (sec) {
                    ExploreSection.ESMA -> EsmaScreen()
                    ExploreSection.NAFILE -> NafileScreen(vm)
                    ExploreSection.DAILY -> DailyScreen()
                    ExploreSection.MOSQUE -> MosqueScreen()
                    ExploreSection.QUIZ -> QuizScreen()
                    ExploreSection.FIKIH -> FikihScreen()
                    ExploreSection.ZIKIR -> ZikirScreen()
                    ExploreSection.KERAHAT -> KerahatScreen(vm)
                    ExploreSection.RADYO -> RadioScreen()
                    ExploreSection.DUVAR -> WallpaperScreen()
                    ExploreSection.DUALAR -> DualarScreen()
                    ExploreSection.GUNLER -> GunlerScreen()
                    ExploreSection.PEYGAMBER -> PeygamberScreen()
                    ExploreSection.HADIS -> HadisScreen()
                }
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(2) }) { ScreenTitle("Keşfet", subtitle = "Bilgi, dua ve ilham", emoji = "✨") }
        items(ExploreSection.entries) { s ->
            val subtitle = when (s) {
                ExploreSection.ESMA -> EsmaulHusna.forDate().name
                ExploreSection.MOSQUE -> "${Mosques.list.size} cami, fotoğraflı"
                ExploreSection.NAFILE -> "İşrak, Kuşluk, Evvâbîn, Teheccüd"
                ExploreSection.DAILY -> "Günün metinleri"
                ExploreSection.QUIZ -> "5 kategori, çoktan seçmeli"
                ExploreSection.FIKIH -> "Abdest ve namaz nasıl kılınır"
                ExploreSection.ZIKIR -> "Tesbihat ve serbest zikir"
                ExploreSection.KERAHAT -> "Namaz kılınmayan vakitler"
                ExploreSection.RADYO -> "Canlı tilavet yayınları"
                ExploreSection.DUVAR -> "Kâbe, Mekke, dua ve ayetler"
                ExploreSection.DUALAR -> "Sübhâneke'den Kunut'a, okunuş ve meal"
                ExploreSection.GUNLER -> app.namaztakip.content.DiniGunler.next()?.let { "Sıradaki: ${it.name}" } ?: "Kandil ve bayramlar"
                ExploreSection.PEYGAMBER -> "Kur'an'da adı geçen 25 peygamber"
                ExploreSection.HADIS -> "${app.namaztakip.content.Hadisler.list.size} hadis-i şerif"
            }
            CategoryTile(s, subtitle) { vm.exploreSection.value = s }
        }
    }
}

@Composable
private fun CategoryTile(s: ExploreSection, subtitle: String, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(s.colors.map { Color(it) }))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Text(s.emoji, fontSize = 32.sp, modifier = Modifier.align(Alignment.TopStart))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(s.title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}
