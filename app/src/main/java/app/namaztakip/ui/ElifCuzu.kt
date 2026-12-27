package app.namaztakip.ui

import android.content.Context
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bir okuma örneği: Arapça yazılışı ve Türkçe okunuşu. */
data class Okuma(val ar: String, val tr: String, val audio: String? = null)

data class ElifDers(val title: String, val emoji: String, val info: String, val items: List<Okuma>, val wide: Boolean = false)

/**
 * Elif cüzü: Elif-Bâ'dan sonra adım adım okumaya geçiş.
 * Okunuşlar Türkiye'deki geleneksel Elif-Bâ öğretimine göre yazıldı (ince harflerde e/i/ü, kalın harflerde a/ı/u).
 */
object ElifCuzu {
    val dersler = listOf(
        ElifDers("Üstün (fetha)", "➖",
            "Harfin üstündeki küçük eğik çizgiye üstün denir. İnce harfleri \"e\", kalın harfleri \"a\" sesiyle okuturuz. \"Be üstün be\" deriz.",
            listOf(
                Okuma("اَ", "e"), Okuma("بَ", "be"), Okuma("تَ", "te"), Okuma("ثَ", "se"),
                Okuma("جَ", "ce"), Okuma("حَ", "ha"), Okuma("خَ", "ha"), Okuma("دَ", "de"),
                Okuma("ذَ", "ze"), Okuma("رَ", "ra"), Okuma("زَ", "ze"), Okuma("سَ", "se"),
                Okuma("شَ", "şe"), Okuma("صَ", "sa"), Okuma("ضَ", "da"), Okuma("طَ", "ta"),
                Okuma("ظَ", "za"), Okuma("عَ", "a"), Okuma("غَ", "ğa"), Okuma("فَ", "fe"),
                Okuma("قَ", "ka"), Okuma("كَ", "ke"), Okuma("لَ", "le"), Okuma("مَ", "me"),
                Okuma("نَ", "ne"), Okuma("وَ", "ve"), Okuma("هَ", "he"), Okuma("يَ", "ye"),
            )),
        ElifDers("Esre (kesra)", "⤵️",
            "Harfin altındaki küçük eğik çizgiye esre denir. İnce harfleri \"i\", kalın harfleri \"ı\" sesiyle okuturuz. \"Be esre bi\" deriz.",
            listOf(
                Okuma("اِ", "i"), Okuma("بِ", "bi"), Okuma("تِ", "ti"), Okuma("ثِ", "si"),
                Okuma("جِ", "ci"), Okuma("حِ", "hı"), Okuma("خِ", "hı"), Okuma("دِ", "di"),
                Okuma("رِ", "ri"), Okuma("زِ", "zi"), Okuma("سِ", "si"), Okuma("شِ", "şi"),
                Okuma("صِ", "sı"), Okuma("ضِ", "dı"), Okuma("طِ", "tı"), Okuma("عِ", "ı"),
                Okuma("فِ", "fi"), Okuma("قِ", "kı"), Okuma("كِ", "ki"), Okuma("لِ", "li"),
                Okuma("مِ", "mi"), Okuma("نِ", "ni"), Okuma("هِ", "hi"), Okuma("يِ", "yi"),
            )),
        ElifDers("Ötre (damme)", "🔁",
            "Harfin üstündeki küçük vav şekline ötre denir. İnce harfleri \"ü\", kalın harfleri \"u\" sesiyle okuturuz. \"Be ötre bü\" deriz.",
            listOf(
                Okuma("اُ", "ü"), Okuma("بُ", "bü"), Okuma("تُ", "tü"), Okuma("ثُ", "sü"),
                Okuma("جُ", "cü"), Okuma("حُ", "hu"), Okuma("خُ", "hu"), Okuma("دُ", "dü"),
                Okuma("رُ", "ru"), Okuma("زُ", "zü"), Okuma("سُ", "sü"), Okuma("شُ", "şü"),
                Okuma("صُ", "su"), Okuma("ضُ", "du"), Okuma("طُ", "tu"), Okuma("عُ", "u"),
                Okuma("فُ", "fü"), Okuma("قُ", "ku"), Okuma("كُ", "kü"), Okuma("لُ", "lü"),
                Okuma("مُ", "mü"), Okuma("نُ", "nü"), Okuma("هُ", "hü"), Okuma("يُ", "yü"),
            )),
        ElifDers("Üç hareke bir arada", "🎵",
            "Aynı harfi üstün, esre ve ötre ile sırayla oku. Önce yavaş, sonra biraz daha hızlı.",
            listOf(
                Okuma("اَ اِ اُ", "e i ü"), Okuma("بَ بِ بُ", "be bi bü"), Okuma("تَ تِ تُ", "te ti tü"),
                Okuma("دَ دِ دُ", "de di dü"), Okuma("رَ رِ رُ", "ra ri ru"), Okuma("سَ سِ سُ", "se si sü"),
                Okuma("صَ صِ صُ", "sa sı su"), Okuma("قَ قِ قُ", "ka kı ku"), Okuma("كَ كِ كُ", "ke ki kü"),
                Okuma("لَ لِ لُ", "le li lü"), Okuma("مَ مِ مُ", "me mi mü"), Okuma("نَ نِ نُ", "ne ni nü"),
            ), wide = true),
        ElifDers("Harfleri birleştirme", "🔗",
            "Harfler yan yana gelince birbirine bağlanır. Her harfi harekesiyle oku, sonra birleştir.",
            listOf(
                Okuma("كَتَبَ", "ketebe"), Okuma("ذَهَبَ", "zehebe"), Okuma("جَلَسَ", "celese"),
                Okuma("فَتَحَ", "fetaha"), Okuma("نَصَرَ", "nasara"), Okuma("خَلَقَ", "halaka"),
                Okuma("سَمِعَ", "semia"), Okuma("عَلِمَ", "alime"), Okuma("حَسُنَ", "hasüne"),
                Okuma("قَرَأَ", "karae"), Okuma("وَجَدَ", "vecede"), Okuma("رَزَقَ", "razaka"),
            ), wide = true),
        ElifDers("Cezm (sükûn)", "⭕",
            "Harfin üstündeki küçük yuvarlağa cezm denir. Cezimli harf kendinden önceki harfe bağlanır ve sesi orada durur.",
            listOf(
                Okuma("اَبْ", "eb"), Okuma("اَتْ", "et"), Okuma("اِسْ", "is"), Okuma("اُمْ", "üm"),
                Okuma("قُلْ", "kul"), Okuma("لَمْ", "lem"), Okuma("مِنْ", "min"), Okuma("عَنْ", "an"),
                Okuma("هَلْ", "hel"), Okuma("بَلْ", "bel"), Okuma("قَدْ", "kad"), Okuma("لَنْ", "len"),
            )),
        ElifDers("Tenvin (çift hareke)", "✌️",
            "Harekeler çift yazılırsa sonuna \"n\" sesi eklenir: çift üstün \"en/an\", çift esre \"in/ın\", çift ötre \"ün/un\".",
            listOf(
                Okuma("بًا", "ben"), Okuma("بٍ", "bin"), Okuma("بٌ", "bün"),
                Okuma("اَحَدٌ", "ehadün"), Okuma("عَلِيمٌ", "alîmün"), Okuma("نُورٌ", "nûrun"),
                Okuma("كِتَابًا", "kitâben"), Okuma("رَبًّا", "rabben"), Okuma("قَوْمٍ", "kavmin"),
            ), wide = true),
        ElifDers("Med (uzatma)", "↔️",
            "Üstünden sonra elif, esreden sonra ye, ötreden sonra vav gelirse ses biraz uzatılır.",
            listOf(
                Okuma("بَا", "bâ"), Okuma("بِي", "bî"), Okuma("بُو", "bû"), Okuma("تَا", "tâ"),
                Okuma("نُو", "nû"), Okuma("فِي", "fî"), Okuma("قَالَ", "kâle"), Okuma("قِيلَ", "kîle"),
                Okuma("يَقُولُ", "yekûlü"), Okuma("نُورٌ", "nûrun"), Okuma("دِينٌ", "dînün"), Okuma("كِتَابٌ", "kitâbün"),
            ), wide = true),
        ElifDers("Şedde", "✔️",
            "Harfin üstündeki küçük \"w\" şekline şedde denir. O harf iki kere okunur, biri öncekine bağlanır.",
            listOf(
                Okuma("اَبَّ", "ebbe"), Okuma("رَبِّ", "rabbi"), Okuma("اِنَّ", "inne"), Okuma("ثُمَّ", "sümme"),
                Okuma("حَقٌّ", "hakkun"), Okuma("مُحَمَّدٌ", "muhammedün"), Okuma("اُمَّةٌ", "ümmetün"), Okuma("جَنَّةٌ", "cennetün"),
            ), wide = true),
        ElifDers("Kur'an'dan ilk kelimeler", "🌸",
            "Artık her gün söylediğimiz güzel sözleri okuyabilirsin.",
            listOf(
                Okuma("بِسْمِ اللّٰهِ", "Bismillâhi", "quran/audio/1_1.mp3"),
                Okuma("اَلْحَمْدُ لِلّٰهِ", "Elhamdü lillâhi", "quran/audio/1_2.mp3"),
                Okuma("سُبْحَانَ اللّٰهِ", "Sübhânallâhi"),
                Okuma("اَللّٰهُ اَكْبَرُ", "Allâhü ekber"),
                Okuma("لَا اِلٰهَ اِلَّا اللّٰهُ", "Lâ ilâhe illallâh"),
                Okuma("رَبِّ الْعَالَمِينَ", "Rabbil âlemîn", "quran/audio/1_2.mp3"),
            ), wide = true),
        ElifDers("İlk okuma: İhlâs Sûresi", "📖",
            "Tebrikler! Şimdi bir sûreyi satır satır oku. Takıldığın yerde okunuşa bak.",
            listOf(
                Okuma("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", "Bismillâhirrahmânirrahîm", "quran/audio/1_1.mp3"),
                Okuma("قُلْ هُوَ اللّٰهُ اَحَدٌ", "Kul hüvallâhü ehad", "quran/audio/112_1.mp3"),
                Okuma("اَللّٰهُ الصَّمَدُ", "Allâhüs-samed", "quran/audio/112_2.mp3"),
                Okuma("لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lem yelid ve lem yûled", "quran/audio/112_3.mp3"),
                Okuma("وَلَمْ يَكُنْ لَهُ كُفُوًا اَحَدٌ", "Ve lem yekün lehû küfüven ehad", "quran/audio/112_4.mp3"),
            ), wide = true),
    )

    private fun prefs(c: Context) = c.getSharedPreferences("cocuk", Context.MODE_PRIVATE)
    fun done(c: Context) = (0 until dersler.size).filter { prefs(c).getBoolean("elif_$it", false) }.toSet()
    fun setDone(c: Context, i: Int) = prefs(c).edit().putBoolean("elif_$i", true).apply()
}

@Composable
fun ElifCuzuScreen() {
    val context = LocalContext.current
    var open by rememberSaveable { mutableIntStateOf(-1) }
    var done by remember { mutableStateOf(ElifCuzu.done(context)) }
    ElifCuzu.dersler.getOrNull(open)?.let { d ->
        BackHandler { open = -1 }
        DersScreen(open, d, onFinish = {
            ElifCuzu.setDone(context, open); done = ElifCuzu.done(context)
            open = if (open + 1 < ElifCuzu.dersler.size) open + 1 else -1
        })
        return
    }
    val nextIdx = ElifCuzu.dersler.indices.firstOrNull { it !in done } ?: -1
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3F7CC2), Color(0xFF1C3F6E)))).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Elif Cüzü", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Harfleri öğrendin, şimdi okumaya geçiyoruz. Her gün bir ders, yavaş yavaş.", color = Color.White.copy(alpha = 0.9f))
                LinearProgressIndicator(
                    progress = { done.size / ElifCuzu.dersler.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).clip(RoundedCornerShape(50)),
                    color = Color(0xFFF2C45A), trackColor = Color.White.copy(alpha = 0.25f),
                )
                Text("${done.size} / ${ElifCuzu.dersler.size} ders tamamlandı", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
            }
        }
        items(ElifCuzu.dersler.size) { i ->
            val d = ElifCuzu.dersler[i]
            val isDone = i in done
            val isNext = i == nextIdx
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { open = i }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (isDone) Color(0xFF2E9E6E) else MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) { Text(if (isDone) "✓" else "${i + 1}", color = if (isDone) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("${d.emoji}  ${d.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(if (isNext) "Sıradaki ders" else "${d.items.size} örnek", style = MaterialTheme.typography.bodySmall,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Text(
                "Sesler: Kur'an'dan olan satırlar (Besmele, Fâtiha, İhlâs) hâfız Mişârî Râşid el-Afâsî'nin kaydıdır. Harf ve heceler telefonun Arapça ses motoruyla okunur (Arapça ses yoksa Türkçe). Okunuşlar yaklaşık Türkçe karşılıklardır. Doğru telaffuz için bir hocadan ya da ailenden dinleyerek tekrar etmek en iyisidir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DersScreen(index: Int, d: ElifDers, onFinish: () -> Unit) {
    var shown by remember(index) { mutableStateOf(setOf<Int>()) }
    val speaker = rememberArabicSpeaker()
    val cols = if (d.wide) 1 else 4
    LazyVerticalGrid(
        GridCells.Fixed(cols), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(cols) }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2E9E6E), Color(0xFF145C3E)))).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("${index + 1}. ders", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
                Text("${d.emoji}  ${d.title}", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(d.info, color = Color.White.copy(alpha = 0.92f))
                Text("Önce kendin okumayı dene, sonra karta dokun: okunuşu görünür ve sesli okunur 🔊", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall)
            }
        }
        items(d.items.size, span = { GridItemSpan(1) }) { i ->
            val o = d.items[i]
            val open = i in shown
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(if (open) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { if (!open) shown = shown + i; if (o.audio != null) speaker.play(o.audio) else speaker.speakArabic(o.ar, o.tr) }
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(o.ar, fontSize = if (d.wide) 30.sp else 34.sp, lineHeight = if (d.wide) 52.sp else 50.sp, textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
                }
                Text(if (open) o.tr else "?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    color = if (open) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
        item(span = { GridItemSpan(cols) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                OutlinedButton(onClick = { shown = if (shown.size == d.items.size) emptySet() else d.items.indices.toSet() }, modifier = Modifier.weight(1f)) {
                    Text(if (shown.size == d.items.size) "Okunuşları gizle" else "Hepsini göster")
                }
                Button(onClick = onFinish, modifier = Modifier.weight(1f)) { Text("Dersi bitirdim ✓") }
            }
        }
    }
}
