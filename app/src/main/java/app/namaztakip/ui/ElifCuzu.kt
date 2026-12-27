package app.namaztakip.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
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
data class Okuma(val ar: String, val tr: String, val audio: String? = null, val say: String? = null)

data class ElifDers(val title: String, val emoji: String, val info: String, val items: List<Okuma>, val wide: Boolean = false, val tip: String? = null)

/** Ders haritalı bir kurs (Elif cüzü, Kur'an Öğreniyorum). */
class Kurs(
    val prefsName: String,
    val prefix: String,
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
    val dersler: List<ElifDers>,
    val sections: Map<Int, String>,
    val finishText: String,
    val footer: String,
) {
    private fun prefs(c: Context) = c.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    fun done(c: Context) = dersler.indices.filter { prefs(c).getBoolean("${prefix}_$it", false) }.toSet()
    fun setDone(c: Context, i: Int) = prefs(c).edit().putBoolean("${prefix}_$i", true).apply()
}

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

    val kurs get() = Kurs(
        "cocuk", "elif", "Elif Cüzü", "Harfleri öğrendin, şimdi okumaya geçiyoruz. Her gün bir ders, yavaş yavaş.",
        listOf(Color(0xFF3F7CC2), Color(0xFF1C3F6E)), dersler,
        mapOf(0 to "1. Bölüm · Harekeler", 4 to "2. Bölüm · Okuma kuralları", 9 to "3. Bölüm · Kur'an'a ilk adım"),
        "🏆 Tebrikler! Elif cüzünü bitirdin.",
        "Sesler: Kur'an'dan olan satırlar (Besmele, Fâtiha, İhlâs) hâfız Mişârî Râşid el-Afâsî'nin kaydıdır. Harf ve heceler telefonun Arapça ses motoruyla okunur (Arapça ses yoksa Türkçe). Okunuşlar yaklaşık Türkçe karşılıklardır. Doğru telaffuz için bir hocadan ya da ailenden dinleyerek tekrar etmek en iyisidir.",
    )
}

@Composable
fun ElifCuzuScreen() = KursScreen(ElifCuzu.kurs)

@Composable
fun KursScreen(kurs: Kurs) {
    val context = LocalContext.current
    var open by rememberSaveable { mutableIntStateOf(-1) }
    var done by remember { mutableStateOf(kurs.done(context)) }
    kurs.dersler.getOrNull(open)?.let { d ->
        BackHandler { open = -1 }
        DersScreen(open, d, onFinish = {
            kurs.setDone(context, open); done = kurs.done(context)
            open = if (open + 1 < kurs.dersler.size) open + 1 else -1
        })
        return
    }
    val nextIdx = kurs.dersler.indices.firstOrNull { it !in done } ?: -1
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(kurs.colors)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(kurs.title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(kurs.subtitle, color = Color.White.copy(alpha = 0.9f))
                LinearProgressIndicator(
                    progress = { done.size / kurs.dersler.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).clip(RoundedCornerShape(50)),
                    color = Color(0xFFF2C45A), trackColor = Color.White.copy(alpha = 0.25f),
                )
                Text("${done.size} / ${kurs.dersler.size} ders tamamlandı", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
            }
        }
        // Ders haritası: bölüm bölüm ilerleyen yol. Biten ✓, sıradaki parlak, sonrakiler kilitli.
        val sections = kurs.sections
        val shifts = listOf(0, 70, 100, 70, 0, -70, -100, -70)
        items(kurs.dersler.size) { i ->
            val d = kurs.dersler[i]
            val isDone = i in done
            val isNext = i == nextIdx
            val locked = !isDone && !isNext
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                sections[i]?.let { title ->
                    Text(
                        title, color = Color.White, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = if (i == 0) 4.dp else 18.dp, bottom = 14.dp).clip(RoundedCornerShape(50))
                            .background(Brush.linearGradient(listOf(Color(0xFF2E9E6E), Color(0xFF145C3E))))
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                    )
                }
                val shift = shifts[i % shifts.size].dp
                if (i > 0 && sections[i] == null) {
                    // önceki düğümden bu düğüme küçük noktalar
                    val prev = shifts[(i - 1) % shifts.size].dp
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        listOf(0.25f, 0.5f, 0.75f).forEach { t ->
                            Box(
                                Modifier.offset(x = prev + (shift - prev) * t).padding(vertical = 3.dp).size(8.dp).clip(CircleShape)
                                    .background(if (isDone || isNext) Color(0xFF2E9E6E).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant),
                            )
                        }
                    }
                }
                Column(Modifier.offset(x = shift), horizontalAlignment = Alignment.CenterHorizontally) {
                    val size = if (isNext) 92.dp else 76.dp
                    Box(
                        Modifier.size(size).clip(CircleShape)
                            .background(
                                when {
                                    isDone -> Brush.linearGradient(listOf(Color(0xFF3CC47C), Color(0xFF1C7A4B)))
                                    isNext -> Brush.linearGradient(listOf(Color(0xFFF2C45A), Color(0xFFD98B1E)))
                                    else -> Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.surfaceContainerHigh))
                                },
                            )
                            .clickable {
                                if (locked) android.widget.Toast.makeText(context, "Önce önceki dersi bitir 🔒", android.widget.Toast.LENGTH_SHORT).show()
                                else open = i
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            when { isDone -> "✓"; locked -> "🔒"; else -> d.emoji },
                            fontSize = if (isNext) 36.sp else 28.sp, color = Color.White, fontWeight = FontWeight.Bold,
                        )
                    }
                    if (isNext) Text("BAŞLA", color = Color(0xFFD98B1E), fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                    Text(
                        "${i + 1}. ${d.title}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
                        color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        if (done.size == kurs.dersler.size) item {
            Text(kurs.finishText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = TextAlign.Center)
        }
        item {
            Text(
                kurs.footer,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DersScreen(index: Int, d: ElifDers, onFinish: () -> Unit) {
    val k = LocalContext.current.getSharedPreferences("ui", Context.MODE_PRIVATE).getInt("ar_size", 28) / 28f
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
                Text(d.info, color = Color.White.copy(alpha = 0.92f), fontSize = (15 * k).sp, lineHeight = (22 * k).sp)
                Text("Önce kendin okumayı dene, sonra karta dokun: okunuşu görünür ve sesli okunur 🔊", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall)
            }
        }
        d.tip?.let { tip ->
            item(span = { GridItemSpan(cols) }) {
                Text("⚠️ $tip", style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFF2C45A).copy(alpha = 0.18f)).padding(14.dp))
            }
        }
        items(d.items.size, span = { GridItemSpan(1) }) { i ->
            val o = d.items[i]
            val open = i in shown
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(if (open) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { if (!open) shown = shown + i; if (o.audio != null) speaker.play(o.audio) else speaker.speakArabic(o.say ?: o.ar, o.tr) }
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(o.ar, fontSize = ((if (d.wide) 30 else 34) * k).sp, lineHeight = ((if (d.wide) 52 else 50) * k).sp, textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
                }
                Text(if (open) o.tr else "?", fontSize = (14 * k).sp, fontWeight = FontWeight.Bold,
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
