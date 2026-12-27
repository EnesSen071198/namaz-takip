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
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.width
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
    DUALAR("Dualar", "🤲", listOf(0xFF2E5E8C, 0xFF16304A)),
    GUNLER("Dinî Günler", "📅", listOf(0xFF5B4BA8, 0xFF2A2160)),
    PEYGAMBER("Peygamberler", "🌟", listOf(0xFFB8860B, 0xFF6B4A0B)),
    HADIS("Kırk Hadis", "📜", listOf(0xFF7A3E6E, 0xFF3B1C35)),
    COCUK("Çocuk Köşesi", "🧸", listOf(0xFFFF8C61, 0xFFC2416B)),
    ORUC("Oruç Rehberi", "🌙", listOf(0xFF3D5A98, 0xFF1A2550)),
    ZEKAT("Zekât Hesapla", "💰", listOf(0xFF2E7D4F, 0xFF123A24)),
    HAC("Hac, Umre, Kurban", "🕋", listOf(0xFF3A3A3A, 0xFF111111)),
    SAHABE("Sahabeler", "🤍", listOf(0xFF8A2F8A, 0xFF46204A)),
    TARIH("İslam Tarihi", "🏛️", listOf(0xFF9A4A26, 0xFF4E2817)),
    KAZAORUC("Kaza Orucu", "📆", listOf(0xFF3D5A98, 0xFF1A2550)),
    KABE("Kâbe-i Muazzama", "🕋", listOf(0xFF2A2A2A, 0xFF000000)),
    YAKIN("Yakındaki Camiler", "📍", listOf(0xFF1B6B4F, 0xFF0B2E22)),
}

/** Keşfet ana ekranındaki gruplar. */
private val exploreGroups = listOf(
    Triple("🎧", "Dinle ve izle", listOf(ExploreSection.RADYO, ExploreSection.DUVAR, ExploreSection.MOSQUE, ExploreSection.ZIKIR)),
    Triple("🧸", "Çocuklar ve oyun", listOf(ExploreSection.COCUK, ExploreSection.QUIZ)),
    Triple("🕌", "İbadet rehberi", listOf(ExploreSection.FIKIH, ExploreSection.KERAHAT, ExploreSection.NAFILE, ExploreSection.ORUC, ExploreSection.KAZAORUC, ExploreSection.ZEKAT, ExploreSection.HAC)),
    Triple("🤲", "Dua ve zikir", listOf(ExploreSection.DUALAR, ExploreSection.ESMA, ExploreSection.DAILY, ExploreSection.HADIS)),
    Triple("📚", "Bilgi ve tarih", listOf(ExploreSection.KABE, ExploreSection.PEYGAMBER, ExploreSection.SAHABE, ExploreSection.TARIH, ExploreSection.GUNLER)),
)

@Composable
fun ExploreScreen(vm: MainViewModel, onQibla: () -> Unit = {}) {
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
                    ExploreSection.COCUK -> CocukScreen()
                    ExploreSection.ORUC -> FikihScreen(app.namaztakip.content.Oruc.sections, header = { RamazanDateCard { vm.exploreSection.value = null } })
                    ExploreSection.ZEKAT -> ZekatScreen()
                    ExploreSection.KAZAORUC -> KazaOrucScreen()
                    ExploreSection.KABE -> FikihScreen(app.namaztakip.content.Kabe.sections, "Kaynak: Diyanet İslâm Ansiklopedisi, \"Kâbe\" ve \"Mescid-i Harâm\" maddeleri.")
                    ExploreSection.HAC -> FikihScreen(app.namaztakip.content.HacUmre.sections)
                    ExploreSection.SAHABE -> FikihScreen(app.namaztakip.content.Sahabeler.sections, "Kaynak: Diyanet İslâm Ansiklopedisi.", tileSub = { "Hayatı ve örnekliği" })
                    ExploreSection.YAKIN -> NearbyMosquesScreen()
                    ExploreSection.TARIH -> FikihScreen(app.namaztakip.content.Tarih.sections, "Tarihler milâdîdir. Kaynak: Diyanet İslâm Ansiklopedisi.")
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
        item(span = { GridItemSpan(2) }) { QiblaBanner(onQibla) }
        item(span = { GridItemSpan(2) }) { NearbyBanner { vm.exploreSection.value = ExploreSection.YAKIN } }
        item(span = { GridItemSpan(2) }) { ExploreHero { vm.exploreSection.value = it } }
        exploreGroups.forEach { (gEmoji, gTitle, secs) ->
        item(span = { GridItemSpan(2) }) { GroupHeader(gEmoji, gTitle, MaterialTheme.colorScheme.primary) }
        items(secs) { s ->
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
                ExploreSection.DUALAR -> "Namaz ve günlük dualar, Arapça ve meal"
                ExploreSection.GUNLER -> app.namaztakip.content.DiniGunler.next()?.let { "Sıradaki: ${it.name}" } ?: "Kandil ve bayramlar"
                ExploreSection.PEYGAMBER -> "Kur'an'da adı geçen 25 peygamber"
                ExploreSection.HADIS -> "${app.namaztakip.content.Hadisler.list.size} hadis-i şerif"
                ExploreSection.COCUK -> "Elif-Bâ, oyun, yarışma"
                ExploreSection.ORUC -> "Farzlar, bozanlar, nafile oruç"
                ExploreSection.ZEKAT -> "Nisap ve zekât hesabı"
                ExploreSection.KAZAORUC -> "Borç sayacı ve bilgiler"
                ExploreSection.KABE -> "Tarihi, bölümleri, Mescid-i Harâm"
                ExploreSection.YAKIN -> "En yakın camiler, yol tarifi"
                ExploreSection.HAC -> "Adım adım hac ve umre"
                ExploreSection.SAHABE -> "${app.namaztakip.content.Sahabeler.sections.size} sahabenin hayatı"
                ExploreSection.TARIH -> "Siyer ve önemli olaylar"
            }
            CategoryTile(s, subtitle) { vm.exploreSection.value = s }
        }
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

/** Keşfet'in üstünde günün öne çıkanları: günün esması, sıradaki mübarek gün, çocuk köşesi. */
@Composable
private fun ExploreHero(onOpen: (ExploreSection) -> Unit) {
    val esma = remember { EsmaulHusna.forDate() }
    val next = remember { app.namaztakip.content.DiniGunler.next() }
    val hadis = remember { app.namaztakip.content.Hadisler.list[java.time.LocalDate.now().dayOfYear % app.namaztakip.content.Hadisler.list.size] }
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item { HeroCard("Günün esması", esma.name, esma.meaning, listOf(0xFF1B6B4F, 0xFF0B2E22)) { onOpen(ExploreSection.ESMA) } }
        item { HeroCard("Günün hadisi", "“${hadis.text}”", hadis.source, listOf(0xFF7A3E6E, 0xFF3B1C35)) { onOpen(ExploreSection.HADIS) } }
        next?.let { g ->
            item {
                val left = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), g.date)
                HeroCard("Sıradaki mübarek gün", "${g.emoji} ${g.name}", if (left <= 0) "Bugün" else "$left gün kaldı", listOf(0xFF5B4BA8, 0xFF2A2160)) { onOpen(ExploreSection.GUNLER) }
            }
        }
        item { HeroCard("Çocuklar için", "🧸 Çocuk Köşesi", "Elif-Bâ, hafıza oyunu, yarışma", listOf(0xFFFF8C61, 0xFFC2416B)) { onOpen(ExploreSection.COCUK) } }
    }
}

@Composable
private fun HeroCard(label: String, title: String, sub: String, colors: List<Long>, onClick: () -> Unit) {
    Column(
        Modifier.width(260.dp).height(130.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors.map { Color(it) })).clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
        Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Text(sub, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

@Composable
private fun QiblaBanner(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF2E7FA8), Color(0xFF123F5C)))).clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("🧭", fontSize = 34.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Kıble pusulası", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Kâbe yönünü bul", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        Text("Aç ›", color = Color(0xFFF2C45A), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NearbyBanner(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1F6F8B), Color(0xFF0E3A4A))))
            .clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("📍", fontSize = 28.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Yakındaki camiler", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("En yakın camiyi bul, yol tarifi al", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = Color.White, fontSize = 28.sp)
    }
}
