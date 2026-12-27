package app.namaztakip.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private enum class Kids(val title: String, val emoji: String, val sub: String, val colors: List<Long>) {
    ELIFBA("Elif-Bâ", "🔤", "Arap harflerini tanı", listOf(0xFF2E9E6E, 0xFF145C3E)),
    ELIFCUZ("Elif Cüzü", "📘", "Harekeler ve ilk okuma", listOf(0xFF3F7CC2, 0xFF1C3F6E)),
    KISSA("Peygamber Kıssaları", "📜", "Kısa ve güzel hikâyeler", listOf(0xFF8A5A2B, 0xFF4A2E14)),
    HAFIZA("Hafıza Oyunu", "🧩", "Eşleri bul", listOf(0xFF5B8FD9, 0xFF2D4F8A)),
    YARISMA("Bilgi Yarışması", "⭐", "Kolay sorular, yıldız topla", listOf(0xFFE0A21F, 0xFF8A5A0B)),
    NAMAZ("Namazı Öğreniyorum", "🧎", "Adım adım namaz", listOf(0xFF7B5CC4, 0xFF3E2A72)),
    AHLAK("Güzel Davranışlar", "💚", "Güzel ahlak kartları", listOf(0xFFD9573B, 0xFF7A2A18)),
    ESMA("İlk Duam", "🤲", "Kısa dualar ve anlamları", listOf(0xFF0E7C86, 0xFF07434A)),
}

@Composable
fun CocukScreen() {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    open?.let { name ->
        BackHandler { open = null }
        when (Kids.valueOf(name)) {
            Kids.ELIFBA -> ElifBa()
            Kids.ELIFCUZ -> ElifCuzuScreen()
            Kids.KISSA -> KidsList(kissalar)
            Kids.HAFIZA -> MemoryGame()
            Kids.YARISMA -> KidsQuiz()
            Kids.NAMAZ -> KidsList(namazSteps)
            Kids.AHLAK -> KidsList(ahlak)
            Kids.ESMA -> KidsList(ilkDualar)
        }
        return
    }
    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFFC857), Color(0xFFFF8C61)))).padding(20.dp),
            ) {
                Text("Merhaba küçük dostum! 👋", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Oyna, öğren, yıldız topla. Ailenle birlikte keşfetmeyi unutma.", color = Color.White.copy(alpha = 0.92f))
            }
        }
        items(Kids.entries) { k ->
            Box(
                Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(k.colors.map { Color(it) })).clickable { open = k.name }.padding(16.dp),
            ) {
                Text(k.emoji, fontSize = 38.sp, modifier = Modifier.align(Alignment.TopStart))
                Column(Modifier.align(Alignment.BottomStart)) {
                    Text(k.title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(k.sub, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
            }
        }
    }
}

// ---------- Elif-Bâ ----------
private data class Harf(val ch: String, val name: String, val note: String)

/** Harflerin harekeli Arapça adları (Arapça ses motoru doğru okusun diye), harfler listesiyle aynı sırada. */
private val harfArapcaAd = listOf(
    "أَلِفْ", "بَاءْ", "تَاءْ", "ثَاءْ", "جِيمْ", "حَاءْ", "خَاءْ", "دَالْ", "ذَالْ", "رَاءْ", "زَايْ", "سِينْ", "شِينْ", "صَادْ", "ضَادْ", "طَاءْ", "ظَاءْ", "عَيْنْ", "غَيْنْ", "فَاءْ", "قَافْ", "كَافْ", "لَامْ", "مِيمْ", "نُونْ", "وَاوْ", "هَاءْ", "يَاءْ",
)

private val harfler = listOf(
    Harf("ا", "Elif", "Uzun a sesi verir, ilk harftir."), Harf("ب", "Be", "Altında bir nokta var."),
    Harf("ت", "Te", "Üstünde iki nokta var."), Harf("ث", "Se", "Üstünde üç nokta var, dil ucu dişlere değer."),
    Harf("ج", "Cim", "Göbeğinde bir nokta var."), Harf("ح", "Ha", "Boğazın ortasından, yumuşak h."),
    Harf("خ", "Hı", "Üstünde bir nokta, hırıltılı h."), Harf("د", "Dal", "Küçük bir köşe gibi."),
    Harf("ذ", "Zel", "Dal'ın noktalısı, peltek z."), Harf("ر", "Ra", "Kayar gibi aşağı iner."),
    Harf("ز", "Ze", "Ra'nın noktalısı."), Harf("س", "Sin", "Üç küçük diş."),
    Harf("ش", "Şın", "Sin'in üç noktalısı."), Harf("ص", "Sad", "Kalın s sesi."),
    Harf("ض", "Dad", "Sad'ın noktalısı, kalın d."), Harf("ط", "Tı", "Kalın t sesi."),
    Harf("ظ", "Zı", "Tı'nın noktalısı."), Harf("ع", "Ayn", "Boğazdan çıkan özel bir ses."),
    Harf("غ", "Gayn", "Ayn'ın noktalısı, gırtlaktan ğ."), Harf("ف", "Fe", "Üstünde bir nokta."),
    Harf("ق", "Kaf", "Üstünde iki nokta, kalın k."), Harf("ك", "Kef", "İnce k sesi."),
    Harf("ل", "Lam", "Uzun bir çengel."), Harf("م", "Mim", "Küçük bir yuvarlak."),
    Harf("ن", "Nun", "Çanak gibi, üstünde bir nokta."), Harf("و", "Vav", "Küçük bir halka ve kuyruk."),
    Harf("ه", "He", "Yumuşak h sesi."), Harf("ي", "Ye", "Altında iki nokta."),
)

@Composable
private fun ElifBa() {
    var sel by rememberSaveable { mutableIntStateOf(0) }
    val speaker = rememberArabicSpeaker()
    val h = harfler[sel]
    LazyVerticalGrid(
        GridCells.Fixed(4), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(4) }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2E9E6E), Color(0xFF145C3E)))).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(h.ch, color = Color.White, fontSize = 96.sp, modifier = Modifier.clickable { speaker.speakArabic(harfArapcaAd[sel], h.name) })
                Text(h.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(h.note, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { sel = (sel - 1 + harfler.size) % harfler.size }) { Text("◀", color = Color.White) }
                    Button(onClick = { speaker.speakArabic(harfArapcaAd[sel], h.name) }) { Text("🔊 Dinle") }
                    OutlinedButton(onClick = { sel = (sel + 1) % harfler.size }) { Text("▶", color = Color.White) }
                }
                Text("${sel + 1} / ${harfler.size}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
            }
        }
        items(harfler.size) { i ->
            val active = i == sel
            Column(
                Modifier.aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                    .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { sel = i; speaker.speakArabic(harfArapcaAd[i], harfler[i].name) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Text(harfler[i].ch, fontSize = 30.sp, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface)
                Text(harfler[i].name, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ---------- Hafıza oyunu ----------
private val memoryIcons = listOf("🕌", "🌙", "⭐", "📖", "🤲", "📿", "🌴", "🐪")

@Composable
private fun MemoryGame() {
    var round by remember { mutableIntStateOf(0) }
    val cards = remember(round) { (memoryIcons + memoryIcons).shuffled() }
    val matched = remember(round) { mutableStateListOf<Int>() }
    val shown = remember(round) { mutableStateListOf<Int>() }
    var moves by remember(round) { mutableIntStateOf(0) }
    val best = remember { mutableIntStateOf(0) }
    LaunchedEffect(shown.size, round) {
        if (shown.size == 2) {
            val (a, b) = shown[0] to shown[1]
            if (cards[a] == cards[b]) { matched += a; matched += b; shown.clear() } else { delay(800); shown.clear() }
        }
    }
    val done = matched.size == cards.size
    LaunchedEffect(done) { if (done && (best.intValue == 0 || moves < best.intValue)) best.intValue = moves }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hamle: $moves", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (best.intValue > 0) Text("En iyi: ${best.intValue}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        if (done) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎉 Maşallah, hepsini buldun!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$moves hamlede bitirdin.")
                Button(onClick = { round++ }, Modifier.padding(top = 8.dp)) { Text("Yeniden oyna") }
            }
        }
        LazyVerticalGrid(
            GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(cards.size) { i ->
                val open = i in matched || i in shown
                val scale by animateFloatAsState(if (open) 1f else 0.94f, label = "card")
                Box(
                    Modifier.aspectRatio(0.8f).scale(scale).clip(RoundedCornerShape(16.dp))
                        .background(
                            if (i in matched) Brush.linearGradient(listOf(Color(0xFF2E9E6E), Color(0xFF145C3E)))
                            else if (open) Brush.linearGradient(listOf(Color(0xFFFFF4D6), Color(0xFFFFE2A8)))
                            else Brush.linearGradient(listOf(Color(0xFF3F7CC2), Color(0xFF1C3F6E)))
                        )
                        .clickable(enabled = !open && shown.size < 2) { shown += i; if (shown.size == 2) moves++ },
                    contentAlignment = Alignment.Center,
                ) { Text(if (open) cards[i] else "?", fontSize = if (open) 34.sp else 26.sp, color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ---------- Çocuk yarışması ----------
private data class KQ(val q: String, val options: List<String>, val answer: Int)

private val kidsQuestions = listOf(
    KQ("Günde kaç vakit namaz kılarız?", listOf("3", "5", "7"), 1),
    KQ("Kur'an-ı Kerim'in ilk suresi hangisidir?", listOf("Fâtiha", "İhlâs", "Kevser"), 0),
    KQ("Peygamberimizin adı nedir?", listOf("Hz. Mûsâ", "Hz. Muhammed", "Hz. Nûh"), 1),
    KQ("Müslümanların kıblesi neresidir?", listOf("Kâbe", "Kudüs", "Medine"), 0),
    KQ("Ramazan ayında ne tutarız?", listOf("Oruç", "Kurban", "Hac"), 0),
    KQ("Yemeğe başlarken ne deriz?", listOf("Elhamdülillah", "Bismillah", "Maşallah"), 1),
    KQ("Yemekten sonra ne deriz?", listOf("Elhamdülillah", "İnşallah", "Estağfirullah"), 0),
    KQ("Namazdan önce ne alırız?", listOf("Abdest", "Kitap", "Tesbih"), 0),
    KQ("Peygamberimiz hangi şehirde doğdu?", listOf("Medine", "Mekke", "Kudüs"), 1),
    KQ("Hz. Nûh neyle kurtuldu?", listOf("Gemi", "Deve", "At"), 0),
    KQ("Bir Müslüman başka bir Müslümana ne verir?", listOf("Selam", "Sırt", "Söz"), 0),
    KQ("Hz. Yûnus'u ne yuttu?", listOf("Büyük bir balık", "Bir aslan", "Bir kuş"), 0),
    KQ("Cuma namazı haftanın hangi günü kılınır?", listOf("Pazartesi", "Cuma", "Pazar"), 1),
    KQ("Kur'an-ı Kerim kaç suredir?", listOf("114", "30", "99"), 0),
    KQ("Allah'ın güzel isimlerine ne denir?", listOf("Esmâ-ül Hüsnâ", "Ezan", "Kamet"), 0),
    KQ("Hz. İbrâhim'i ateşten kim korudu?", listOf("Allah", "Arkadaşları", "Yağmur"), 0),
    KQ("Kurban Bayramı kaç gündür?", listOf("2", "3", "4"), 2),
    KQ("Ezanı kim okur?", listOf("Müezzin", "Öğretmen", "Doktor"), 0),
)

@Composable
private fun KidsQuiz() {
    var round by remember { mutableIntStateOf(0) }
    val qs = remember(round) { kidsQuestions.shuffled().take(10).map { q -> val sh = q.options.indices.shuffled(); KQ(q.q, sh.map { q.options[it] }, sh.indexOf(q.answer)) } }
    var idx by remember(round) { mutableIntStateOf(0) }
    var stars by remember(round) { mutableIntStateOf(0) }
    var picked by remember(round, idx) { mutableStateOf<Int?>(null) }
    LaunchedEffect(picked) { if (picked != null) { delay(1100); idx++ } }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("⭐".repeat(stars).ifEmpty { "Yıldız topla!" }, fontSize = 22.sp)
        if (idx >= qs.size) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFE0A21F), Color(0xFF8A5A0B)))).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(if (stars >= 8) "🏆" else if (stars >= 5) "🎉" else "🌱", fontSize = 56.sp)
                Text("${qs.size} sorudan $stars yıldız!", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(if (stars >= 8) "Maşallah, harikasın!" else "Tekrar oynayarak daha çok yıldız toplayabilirsin.", color = Color.White)
                Button(onClick = { round++ }, Modifier.padding(top = 10.dp)) { Text("Yeniden oyna") }
            }
            return@Column
        }
        val q = qs[idx]
        Text("Soru ${idx + 1} / ${qs.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(q.q, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        q.options.forEachIndexed { i, o ->
            val bg = when {
                picked == null -> MaterialTheme.colorScheme.surfaceContainerHigh
                i == q.answer -> Color(0xFF2E9E6E)
                i == picked -> Color(0xFFD9573B)
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(bg)
                    .clickable(enabled = picked == null) { picked = i; if (i == q.answer) stars++ }.padding(20.dp),
            ) {
                Text(o, style = MaterialTheme.typography.titleLarge, color = if (picked != null && (i == q.answer || i == picked)) Color.White else MaterialTheme.colorScheme.onSurface)
            }
        }
        picked?.let { Text(if (it == q.answer) "Aferin! ✅" else "Doğrusu: ${q.options[q.answer]}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
    }
}

// ---------- Listeler ----------
private data class KidCard(val emoji: String, val title: String, val text: String)

private val namazSteps = listOf(
    KidCard("💧", "1. Abdest al", "Ellerini, ağzını, burnunu, yüzünü, kollarını yıka; başını mesh et, ayaklarını yıka."),
    KidCard("🧭", "2. Kıbleye dön", "Kâbe'nin olduğu yöne dön. Uygulamadaki Kıble pusulası sana yardım eder."),
    KidCard("💭", "3. Niyet et", "Hangi namazı kılacağını kalbinden geçir."),
    KidCard("🙌", "4. Tekbir al", "Ellerini kulaklarına kaldır ve \"Allâhü ekber\" de."),
    KidCard("🧍", "5. Kıyam", "Ayakta dur, Sübhâneke, Fâtiha ve bir kısa sure oku."),
    KidCard("🙇", "6. Rükû", "Eğil, ellerini dizlerine koy ve üç kez \"Sübhâne rabbiye'l-azîm\" de."),
    KidCard("🧎", "7. Secde", "Alnını, burnunu yere koy ve üç kez \"Sübhâne rabbiye'l-a'lâ\" de. İki kez secde et."),
    KidCard("🪑", "8. Oturuş", "Son rekâtta otur, Ettehiyyâtü ve salavatları oku."),
    KidCard("👋", "9. Selam", "Önce sağa sonra sola \"Esselâmü aleyküm ve rahmetullâh\" diyerek selam ver."),
)

private val ahlak = listOf(
    KidCard("👋", "Selam ver", "Tanıdığın ve tanımadığın herkese selam ver. Peygamberimiz selamı yaymayı tavsiye etti."),
    KidCard("🍽️", "Bismillah de", "Yemeğe besmeleyle başla, sağ elinle ye, bitince Elhamdülillah de."),
    KidCard("🙏", "Teşekkür et", "Sana iyilik yapana teşekkür et. İnsanlara teşekkür etmeyen Allah'a da şükretmez."),
    KidCard("😊", "Gülümse", "Kardeşine gülümsemek sadakadır."),
    KidCard("🤝", "Paylaş", "Oyuncaklarını ve yiyeceğini arkadaşlarınla paylaş."),
    KidCard("👵", "Büyüklerini say", "Anne babana \"öf\" bile deme, onlara yardım et."),
    KidCard("🗣️", "Doğru söyle", "Her zaman doğruyu söyle, şaka yaparken bile yalan söyleme."),
    KidCard("🐱", "Hayvanları sev", "Hayvanlara iyi davran, susuz kalanlara su ver."),
    KidCard("🧹", "Temiz ol", "Temizlik imanın yarısıdır. Ellerini yıka, odanı topla."),
    KidCard("🌳", "Doğayı koru", "Bir ağaç dikmek bile sadakadır. Çöpünü yere atma."),
)

private val kissalar = listOf(
    KidCard("🚢", "Hz. Nûh ve büyük gemi", "Hz. Nûh, insanları yıllarca Allah'a inanmaya çağırdı. Çoğu dinlemedi. Allah'ın emriyle büyük bir gemi yaptı. Tufan geldiğinde inananlar ve hayvanlar gemiye bindi ve kurtuldu. Ders: Sabırla doğruyu anlatmaya devam etmek."),
    KidCard("🌹", "Hz. İbrâhim ve serinleyen ateş", "Hz. İbrâhim putlara değil, yalnız Allah'a ibadet edilmesi gerektiğini anlattı. Onu ateşe attılar ama Allah ateşe \"serin ve selamet ol\" dedi, ona hiçbir şey olmadı. Ders: Allah'a güvenen yalnız kalmaz."),
    KidCard("🐋", "Hz. Yûnus ve balık", "Hz. Yûnus kavminden ayrılıp bir gemiye bindi. Denize düştü ve büyük bir balık onu yuttu. Balığın karnında \"Lâ ilâhe illâ ente sübhâneke innî küntü minez-zâlimîn\" diye dua etti. Allah onu kurtardı. Ders: Zor anda dua etmek."),
    KidCard("🌊", "Hz. Mûsâ ve yarılan deniz", "Firavun, İsrâiloğulları'na zulmediyordu. Hz. Mûsâ onları alıp yola çıktı. Önlerine deniz çıktı, arkalarından Firavun'un askerleri geliyordu. Allah'ın emriyle Hz. Mûsâ asâsını denize vurdu, deniz yarıldı ve kurtuldular. Ders: Umut hiç kesilmez."),
    KidCard("🌙", "Hz. Yûsuf ve kardeşleri", "Hz. Yûsuf'u kıskanan kardeşleri onu bir kuyuya attılar. Yıllar sonra Yûsuf Mısır'da büyük bir yönetici oldu. Kardeşleri yardım istemeye geldiğinde onları affetti. Ders: Affetmek büyüklüktür."),
    KidCard("🐜", "Hz. Süleymân ve karınca", "Hz. Süleymân ordusuyla geçerken bir karınca arkadaşlarına \"Yuvalarınıza girin, sizi fark etmeden ezmesinler\" dedi. Hz. Süleymân bunu duyunca gülümsedi ve Allah'a şükretti. Ders: En küçük canlıya bile dikkat etmek."),
    KidCard("🐪", "Peygamberimiz ve ağlayan deve", "Peygamberimiz bir bahçeye girdiğinde bir devenin ağladığını gördü. Yanına gidip başını okşadı. Sahibine, deveyi aç bırakıp çok yorduğunu söyledi ve ona iyi bakmasını istedi. Ders: Hayvanlara merhamet etmek."),
    KidCard("🕸️", "Sevr mağarası ve örümcek", "Hicret yolculuğunda Peygamberimiz ve Hz. Ebû Bekir bir mağaraya saklandı. Mağaranın girişine bir örümcek ağ ördü, bir güvercin yuva yaptı. Arayanlar \"Burada kimse yok\" deyip gitti. Ders: Allah, kendisine güvenenleri korur."),
    KidCard("🍞", "Peygamberimiz ve komşu", "Peygamberimiz \"Komşusu açken tok yatan bizden değildir\" buyurdu. Evde yemek pişince komşuya da bir tabak göndermeyi tavsiye etti. Ders: Paylaşmak ve komşuyu gözetmek."),
)

private val ilkDualar = listOf(
    KidCard("🌸", "Besmele", "Bismillâhirrahmânirrahîm.\nRahmân ve Rahîm olan Allah'ın adıyla."),
    KidCard("💚", "Elhamdülillah", "Hamd Allah'a mahsustur. Bir nimete kavuşunca söyleriz."),
    KidCard("✨", "Sübhânallah", "Allah her türlü eksiklikten uzaktır. Güzel bir şey görünce söyleriz."),
    KidCard("🌟", "Maşallah", "Allah dilemiş. Güzel bir şeyi beğenince söyleriz."),
    KidCard("🌙", "İnşallah", "Allah dilerse. Gelecekte yapacağımız bir şeyden bahsederken söyleriz."),
    KidCard("🤲", "Estağfirullah", "Allah'tan bağışlanma dilerim. Bir hata yapınca söyleriz."),
    KidCard("🛏️", "Uyurken", "Bismike Allâhümme emûtü ve ahyâ.\nAllah'ım, senin adınla uyur ve uyanırım."),
    KidCard("🎓", "Ders çalışırken", "Rabbi zidnî ilmâ.\nRabbim, ilmimi artır."),
    KidCard("👨‍👩‍👧", "Anne baba için", "Rabbi'rhamhümâ kemâ rabbeyânî sağîrâ.\nRabbim, beni küçükken büyüttükleri gibi onlara merhamet et."),
)

@Composable
private fun KidsList(list: List<KidCard>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(list) { c ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(c.emoji, fontSize = 36.sp)
                Spacer(Modifier.padding(6.dp))
                Column {
                    Text(c.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(c.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
