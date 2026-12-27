package app.namaztakip.ui

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Duvar kağıdı: ya bir fotoğraf (asset) ya da uygulamanın çizdiği dua/ayet/Kâbe tasarımı. */
sealed class Wallpaper {
    data class Photo(val asset: String, val title: String, val credit: String) : Wallpaper()
    data class Verse(val arabic: String, val meal: String, val source: String, val palette: Int) : Wallpaper()
    data class Art(val kind: Int, val palette: Int) : Wallpaper()
}

object Wallpapers {
    val palettes = listOf(
        intArrayOf(0xFF061A14.toInt(), 0xFF0F5C45.toInt(), 0xFF1E8A66.toInt()),
        intArrayOf(0xFF060B1E.toInt(), 0xFF13224A.toInt(), 0xFF2E4A86.toInt()),
        intArrayOf(0xFF1B1446.toInt(), 0xFF5A2A6E.toInt(), 0xFFE07D4F.toInt()),
        intArrayOf(0xFF2A1A08.toInt(), 0xFF6B4A0B.toInt(), 0xFFC9A24A.toInt()),
        intArrayOf(0xFF052A33.toInt(), 0xFF0E6E78.toInt(), 0xFF4DB3B8.toInt()),
        intArrayOf(0xFF1A0B12.toInt(), 0xFF4A1A2C.toInt(), 0xFF8E3E5C.toInt()),
        intArrayOf(0xFF0B0B0F.toInt(), 0xFF1D1D26.toInt(), 0xFF3A3A4A.toInt()),
        intArrayOf(0xFF0B2559.toInt(), 0xFF1D4F9C.toInt(), 0xFF31A9B8.toInt()),
        intArrayOf(0xFF3D0A14.toInt(), 0xFF8A2A3A.toInt(), 0xFFE0A070.toInt()),
        intArrayOf(0xFF0C3A1E.toInt(), 0xFF1F7A3E.toInt(), 0xFF8FC98A.toInt()),
        intArrayOf(0xFF1A2550.toInt(), 0xFF6A6FB0.toInt(), 0xFFF0A9A0.toInt()),
    )

    val verses = listOf(
        Triple("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", "Rahmân ve Rahîm olan Allah'ın adıyla.", "Besmele"),
        Triple("إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Şüphesiz zorlukla beraber bir kolaylık vardır.", "İnşirâh 6"),
        Triple("أَلَا بِذِكْرِ اللّٰهِ تَطْمَئِنُّ الْقُلُوبُ", "Bilesiniz ki kalpler ancak Allah'ı anmakla huzur bulur.", "Ra'd 28"),
        Triple("حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ", "Allah bize yeter. O ne güzel vekildir.", "Âl-i İmrân 173"),
        Triple("فَاذْكُرُونِي أَذْكُرْكُمْ", "Öyleyse yalnız beni anın ki ben de sizi anayım.", "Bakara 152"),
        Triple("وَهُوَ مَعَكُمْ أَيْنَ مَا كُنْتُمْ", "Nerede olursanız olun, O sizinle beraberdir.", "Hadîd 4"),
        Triple("رَبِّ زِدْنِي عِلْمًا", "Rabbim! İlmimi artır.", "Tâhâ 114"),
        Triple("لَا تَحْزَنْ إِنَّ اللّٰهَ مَعَنَا", "Üzülme, Allah bizimle beraberdir.", "Tevbe 40"),
        Triple("وَمَنْ يَتَوَكَّلْ عَلَى اللّٰهِ فَهُوَ حَسْبُهُ", "Kim Allah'a tevekkül ederse, O ona yeter.", "Talâk 3"),
        Triple("اللّٰهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ", "Allah göklerin ve yerin nurudur.", "Nûr 35"),
        Triple("وَاصْبِرْ فَإِنَّ اللّٰهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ", "Sabret, çünkü Allah iyilik yapanların mükâfatını zayi etmez.", "Hûd 115"),
        Triple("رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.", "Bakara 201"),
        Triple("لَا إِلٰهَ إِلَّا اللّٰهُ مُحَمَّدٌ رَسُولُ اللّٰهِ", "Allah'tan başka ilah yoktur. Muhammed Allah'ın elçisidir.", "Kelime-i Tevhid"),
        Triple("سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ سُبْحَانَ اللّٰهِ الْعَظِيمِ", "Allah'ı hamd ile tesbih ederim. Yüce Allah'ı tesbih ederim.", "Buhârî, Deavât 65"),
        Triple("قُلْ هُوَ اللّٰهُ أَحَدٌ", "De ki: O Allah birdir.", "İhlâs 1"),
        Triple("وَقُلْ رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", "De ki: Rabbim! Onlar beni küçükken nasıl yetiştirdilerse sen de onlara öyle merhamet et.", "İsrâ 24"),
        Triple("إِنَّ اللّٰهَ مَعَ الصَّابِرِينَ", "Şüphesiz Allah sabredenlerle beraberdir.", "Bakara 153"),
        Triple("وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضٰى", "Rabbin sana verecek, sen de razı olacaksın.", "Duhâ 5"),
        Triple("فَإِنِّي قَرِيبٌ", "Şüphesiz ben çok yakınım.", "Bakara 186"),
        Triple("وَمَا تَوْفِيقِي إِلَّا بِاللّٰهِ", "Başarım ancak Allah'ın yardımıyladır.", "Hûd 88"),
        Triple("الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِينَ", "Hamd, âlemlerin Rabbi Allah'a mahsustur.", "Fâtiha 2"),
        Triple("وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ", "Rahmetim her şeyi kuşatmıştır.", "A'râf 156"),
        Triple("لَا يُكَلِّفُ اللّٰهُ نَفْسًا إِلَّا وُسْعَهَا", "Allah hiç kimseye gücünün yeteceğinden fazlasını yüklemez.", "Bakara 286"),
        Triple("وَإِنَّكَ لَعَلٰى خُلُقٍ عَظِيمٍ", "Şüphesiz sen yüce bir ahlâk üzeresin.", "Kalem 4"),
        Triple("رَبِّ اشْرَحْ لِي صَدْرِي", "Rabbim! Göğsümü genişlet.", "Tâhâ 25"),
        Triple("اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ", "Allah'ım! Muhammed'e salât eyle.", "Salavat"),
        Triple("أَسْتَغْفِرُ اللّٰهَ", "Allah'tan bağışlanma dilerim.", "İstiğfar"),
        Triple("مَا شَاءَ اللّٰهُ لَا قُوَّةَ إِلَّا بِاللّٰهِ", "Allah'ın dilediği olur. Güç ancak Allah'ındır.", "Kehf 39"),
        Triple("وَاللّٰهُ خَيْرُ الرَّازِقِينَ", "Allah rızık verenlerin en hayırlısıdır.", "Cuma 11"),
        Triple("إِنَّ رَبِّي قَرِيبٌ مُجِيبٌ", "Şüphesiz Rabbim çok yakındır, duaları kabul edendir.", "Hûd 61"),
        Triple("فَصَبْرٌ جَمِيلٌ", "Artık bana düşen güzelce sabretmektir.", "Yûsuf 18"),
        Triple("وَلَا تَيْأَسُوا مِنْ رَوْحِ اللّٰهِ", "Allah'ın rahmetinden ümit kesmeyin.", "Yûsuf 87"),
        Triple("ادْعُونِي أَسْتَجِبْ لَكُمْ", "Bana dua edin, size karşılık vereyim.", "Mü'min 60"),
        Triple("وَتَوَكَّلْ عَلَى اللّٰهِ", "Allah'a tevekkül et.", "Ahzâb 3"),
        Triple("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Elbette zorlukla beraber bir kolaylık vardır.", "İnşirâh 5"),
        Triple("وَاللّٰهُ يُحِبُّ الْمُحْسِنِينَ", "Allah iyilik yapanları sever.", "Âl-i İmrân 134"),
        Triple("إِنَّ اللّٰهَ يُحِبُّ الْمُتَوَكِّلِينَ", "Şüphesiz Allah tevekkül edenleri sever.", "Âl-i İmrân 159"),
        Triple("رَبَّنَا تَقَبَّلْ مِنَّا", "Rabbimiz! Bizden kabul buyur.", "Bakara 127"),
        Triple("رَبِّ هَبْ لِي مِنَ الصَّالِحِينَ", "Rabbim! Bana salihlerden olacak bir evlat bağışla.", "Sâffât 100"),
        Triple("سَلَامٌ قَوْلًا مِنْ رَبٍّ رَحِيمٍ", "Çok merhametli Rab'den bir söz olarak selam.", "Yâsîn 58"),
        Triple("وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ", "Biz ona şah damarından daha yakınız.", "Kâf 16"),
        Triple("فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "O hâlde Rabbinizin hangi nimetlerini yalanlayabilirsiniz?", "Rahmân 13"),
        Triple("كُلُّ نَفْسٍ ذَائِقَةُ الْمَوْتِ", "Her canlı ölümü tadacaktır.", "Âl-i İmrân 185"),
        Triple("وَقُولُوا لِلنَّاسِ حُسْنًا", "İnsanlara güzel söz söyleyin.", "Bakara 83"),
        Triple("إِنَّ الصَّلَاةَ تَنْهٰى عَنِ الْفَحْشَاءِ وَالْمُنْكَرِ", "Şüphesiz namaz hayâsızlıktan ve kötülükten alıkoyar.", "Ankebût 45"),
        Triple("وَأَقِمِ الصَّلَاةَ لِذِكْرِي", "Beni anmak için namaz kıl.", "Tâhâ 14"),
        Triple("هُوَ الْأَوَّلُ وَالْآخِرُ وَالظَّاهِرُ وَالْبَاطِنُ", "O, ilk ve sondur; zâhir ve bâtındır.", "Hadîd 3"),
        Triple("لَا إِلٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "Senden başka ilah yoktur. Seni tenzih ederim. Ben gerçekten zalimlerden oldum.", "Enbiyâ 87"),
        Triple("رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ", "Rabbim! Bana indireceğin her hayra muhtacım.", "Kasas 24"),
        Triple("وَبِالْوَالِدَيْنِ إِحْسَانًا", "Anne babaya iyilik edin.", "İsrâ 23"),
        Triple("إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ", "Müminler ancak kardeştir.", "Hucurât 10"),
        Triple("وَمَنْ أَحْيَاهَا فَكَأَنَّمَا أَحْيَا النَّاسَ جَمِيعًا", "Kim bir cana hayat verirse bütün insanlara hayat vermiş gibidir.", "Mâide 32"),
        Triple("سُبْحَانَ اللّٰهِ · اَلْحَمْدُ لِلّٰهِ · اَللّٰهُ أَكْبَرُ", "Allah'ı tenzih ederim · Hamd Allah'adır · Allah en büyüktür.", "Tesbihat"),
        Triple("لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ", "Güç ve kuvvet ancak Allah'tandır.", "Buhârî, Deavât 50"),
        Triple("حَسْبِيَ اللّٰهُ لَا إِلٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ", "Allah bana yeter. O'ndan başka ilah yoktur. Ben O'na tevekkül ettim.", "Tevbe 129"),
    )

    fun all(context: Context): List<Wallpaper> {
        val photos = runCatching {
            val text = context.assets.open("wallpapers/credits.json").bufferedReader().use { it.readText() }
            Json.parseToJsonElement(text).jsonArray.mapNotNull { e ->
                val o = e.jsonObject
                val file = o["file"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val title = o["title"]?.jsonPrimitive?.content?.removePrefix("File:")?.substringBeforeLast('.') ?: ""
                val credit = listOfNotNull(o["artist"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }, o["license"]?.jsonPrimitive?.content)
                    .joinToString(" · ")
                Wallpaper.Photo("wallpapers/$file", title, "Wikimedia Commons · $credit")
            }
        }.getOrDefault(emptyList())
        val art = listOf(
            Wallpaper.Art(0, 1), Wallpaper.Art(0, 3), Wallpaper.Art(0, 6), Wallpaper.Art(0, 2),
            Wallpaper.Art(1, 0), Wallpaper.Art(1, 2), Wallpaper.Art(1, 7), Wallpaper.Art(1, 8),
            Wallpaper.Art(2, 9), Wallpaper.Art(2, 1), Wallpaper.Art(2, 10),
            Wallpaper.Art(3, 2), Wallpaper.Art(3, 5), Wallpaper.Art(3, 1),
            Wallpaper.Art(0, 4), Wallpaper.Art(0, 7), Wallpaper.Art(0, 9), Wallpaper.Art(0, 10),
            Wallpaper.Art(1, 3), Wallpaper.Art(1, 4), Wallpaper.Art(1, 6), Wallpaper.Art(1, 10),
            Wallpaper.Art(2, 0), Wallpaper.Art(2, 3), Wallpaper.Art(2, 5), Wallpaper.Art(2, 8),
            Wallpaper.Art(3, 0), Wallpaper.Art(3, 7), Wallpaper.Art(3, 8), Wallpaper.Art(3, 9),
        )
        val verses = verses.mapIndexed { i, (a, m, s) -> Wallpaper.Verse(a, m, s, i % palettes.size) }
        return art + verses + photos
    }

    /** Duvar kağıdını verilen boyutta çizer (önizleme için küçük, uygulamak için tam boy). */
    fun render(context: Context, w: Wallpaper, width: Int, height: Int): Bitmap? = when (w) {
        is Wallpaper.Photo -> runCatching {
            val src = context.assets.open(w.asset).use { BitmapFactory.decodeStream(it) }
            centerCrop(src, width, height)
        }.getOrNull()
        is Wallpaper.Verse -> drawVerse(w, width, height)
        is Wallpaper.Art -> drawArt(w, width, height)
    }

    private fun centerCrop(src: Bitmap, w: Int, h: Int): Bitmap {
        val scale = maxOf(w.toFloat() / src.width, h.toFloat() / src.height)
        val sw = (w / scale).toInt().coerceAtMost(src.width)
        val sh = (h / scale).toInt().coerceAtMost(src.height)
        val x = (src.width - sw) / 2
        val y = (src.height - sh) / 2
        return Bitmap.createScaledBitmap(Bitmap.createBitmap(src, x, y, sw, sh), w, h, true)
    }

    private fun background(c: Canvas, p: IntArray, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, w * 0.3f, h.toFloat(), p, floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        // Hafif geometrik desen (sekiz köşeli yıldızlar)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w / 540f; color = 0x14FFFFFF }
        val step = w / 5f
        var y = step / 2
        var row = 0
        while (y < h + step) {
            var x = if (row % 2 == 0) step / 2 else step
            while (x < w + step) {
                val r = step * 0.32f
                val path = Path()
                for (i in 0 until 16) {
                    val a = Math.PI * i / 8
                    val rr = if (i % 2 == 0) r else r * 0.62f
                    val px = x + (rr * Math.cos(a)).toFloat(); val py = y + (rr * Math.sin(a)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close(); c.drawPath(path, line)
                x += step
            }
            y += step * 0.87f; row++
        }
        // Üstte yumuşak ışık
        val glow = Paint(Paint.ANTI_ALIAS_FLAG)
        glow.shader = RadialGradient(w / 2f, h * 0.3f, w * 0.8f, 0x33FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glow)
    }

    private fun drawVerse(v: Wallpaper.Verse, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        background(c, palettes[v.palette], w, h)
        val gold = 0xFFF3DDA0.toInt()
        val ar = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); textSize = w * (if (v.arabic.length > 45) 0.075f else 0.095f)
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val tr = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt(); textSize = w * 0.042f; typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC) }
        val src = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = w * 0.032f; letterSpacing = 0.12f; typeface = Typeface.DEFAULT_BOLD }
        val margin = (w * 0.1f).toInt()
        val lw = w - margin * 2
        val arL = StaticLayout.Builder.obtain(v.arabic, 0, v.arabic.length, ar, lw).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(0f, 1.35f).build()
        val trL = StaticLayout.Builder.obtain(v.meal, 0, v.meal.length, tr, lw).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(0f, 1.25f).build()
        val s = v.source.uppercase(java.util.Locale.forLanguageTag("tr"))
        val srcL = StaticLayout.Builder.obtain(s, 0, s.length, src, lw).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        val gap = h * 0.035f
        val total = arL.height + gap * 2 + trL.height + gap + srcL.height
        var y = h * 0.5f - total / 2
        c.save(); c.translate(margin.toFloat(), y); arL.draw(c); c.restore()
        y += arL.height + gap
        val dl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; strokeWidth = w / 360f }
        c.drawLine(w * 0.42f, y, w * 0.58f, y, dl)
        c.drawCircle(w / 2f, y, w / 120f, dl)
        y += gap
        c.save(); c.translate(margin.toFloat(), y); trL.draw(c); c.restore()
        y += trL.height + gap
        c.save(); c.translate(margin.toFloat(), y); srcL.draw(c); c.restore()
        return bmp
    }

    private fun drawArt(a: Wallpaper.Art, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        background(c, palettes[a.palette], w, h)
        val gold = 0xFFE5C579.toInt()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Hilal ve yıldızlar
        p.color = 0xFFF8EBC4.toInt()
        c.drawCircle(w * 0.76f, h * 0.16f, w * 0.07f, p)
        p.color = palettes[a.palette][0]
        c.drawCircle(w * 0.795f, h * 0.15f, w * 0.062f, p)
        p.color = 0xAAFFFFFF.toInt()
        val rnd = java.util.Random(7L + a.kind)
        repeat(40) { c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h * 0.45f, w / 400f + rnd.nextFloat() * w / 300f, p) }
        val ground = h * 0.78f
        if (a.kind == 0) {
            // Kâbe: siyah küp, altın kuşak (perspektifli iki yüz)
            val cx = w / 2f; val s = w * 0.42f
            val front = Path().apply { moveTo(cx - s * 0.62f, ground - s * 0.9f); lineTo(cx + s * 0.18f, ground - s * 0.82f); lineTo(cx + s * 0.18f, ground); lineTo(cx - s * 0.62f, ground - s * 0.05f); close() }
            val side = Path().apply { moveTo(cx + s * 0.18f, ground - s * 0.82f); lineTo(cx + s * 0.62f, ground - s * 0.95f); lineTo(cx + s * 0.62f, ground - s * 0.12f); lineTo(cx + s * 0.18f, ground); close() }
            p.color = 0xFF0C0C0E.toInt(); c.drawPath(front, p)
            p.color = 0xFF1A1A1F.toInt(); c.drawPath(side, p)
            p.color = gold; p.strokeWidth = s * 0.045f; p.style = Paint.Style.STROKE
            c.drawLine(cx - s * 0.62f, ground - s * 0.68f, cx + s * 0.18f, ground - s * 0.61f, p)
            c.drawLine(cx + s * 0.18f, ground - s * 0.61f, cx + s * 0.62f, ground - s * 0.73f, p)
            p.style = Paint.Style.FILL
            // Kapı
            p.color = 0xFFC9A24A.toInt()
            c.drawRect(cx - s * 0.12f, ground - s * 0.42f, cx + s * 0.04f, ground - s * 0.06f, p)
        } else if (a.kind == 2) {
            // Medine: yeşil kubbe ve tek minare
            val cx = w / 2f; val r = w * 0.16f
            p.color = 0xE6000000.toInt()
            c.drawRect(cx - r * 2.2f, ground - r * 0.8f, cx + r * 2.2f, ground, p)
            p.color = 0xFF2E8B57.toInt()
            c.drawCircle(cx, ground - r * 0.8f, r, p)
            c.drawRect(cx - r, ground - r * 0.8f, cx + r, ground - r * 0.5f, p)
            p.color = gold
            c.drawRect(cx - r * 0.05f, ground - r * 2.2f, cx + r * 0.05f, ground - r * 1.75f, p)
            c.drawCircle(cx, ground - r * 2.25f, r * 0.08f, p)
            p.color = 0xE6000000.toInt()
            val mx = cx + r * 2.6f
            c.drawRect(mx - r * 0.13f, ground - r * 4.2f, mx + r * 0.13f, ground, p)
            val cone = Path().apply { moveTo(mx - r * 0.17f, ground - r * 4.2f); lineTo(mx, ground - r * 4.8f); lineTo(mx + r * 0.17f, ground - r * 4.2f); close() }
            c.drawPath(cone, p)
            c.drawRect(mx - r * 0.22f, ground - r * 3.0f, mx + r * 0.22f, ground - r * 2.9f, p)
            c.drawRect(mx - r * 0.22f, ground - r * 1.9f, mx + r * 0.22f, ground - r * 1.8f, p)
        } else if (a.kind == 3) {
            // Ramazan feneri
            val cx = w / 2f; val top = h * 0.3f; val fw = w * 0.26f; val fh = h * 0.3f
            p.color = gold; p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.006f
            c.drawLine(cx, 0f, cx, top - fh * 0.12f, p)
            c.drawCircle(cx, top - fh * 0.08f, fw * 0.08f, p)
            p.style = Paint.Style.FILL
            val glow = android.graphics.RadialGradient(cx, top + fh * 0.5f, fw * 1.4f, 0x88FFD27A.toInt(), 0x00FFD27A, android.graphics.Shader.TileMode.CLAMP)
            val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = glow }
            c.drawCircle(cx, top + fh * 0.5f, fw * 1.4f, gp)
            val cap = Path().apply { moveTo(cx - fw * 0.35f, top + fh * 0.1f); lineTo(cx, top - fh * 0.05f); lineTo(cx + fw * 0.35f, top + fh * 0.1f); close() }
            p.color = gold; c.drawPath(cap, p)
            val body = Path().apply {
                moveTo(cx - fw * 0.3f, top + fh * 0.1f); lineTo(cx + fw * 0.3f, top + fh * 0.1f)
                lineTo(cx + fw * 0.5f, top + fh * 0.5f); lineTo(cx + fw * 0.3f, top + fh * 0.9f)
                lineTo(cx - fw * 0.3f, top + fh * 0.9f); lineTo(cx - fw * 0.5f, top + fh * 0.5f); close()
            }
            p.color = 0xFFFFD98A.toInt(); c.drawPath(body, p)
            p.color = gold; p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.008f
            c.drawPath(body, p)
            c.drawLine(cx, top + fh * 0.1f, cx, top + fh * 0.9f, p)
            c.drawLine(cx - fw * 0.5f, top + fh * 0.5f, cx + fw * 0.5f, top + fh * 0.5f, p)
            p.style = Paint.Style.FILL
            val base = Path().apply { moveTo(cx - fw * 0.3f, top + fh * 0.9f); lineTo(cx + fw * 0.3f, top + fh * 0.9f); lineTo(cx + fw * 0.18f, top + fh); lineTo(cx - fw * 0.18f, top + fh); close() }
            c.drawPath(base, p)
        } else {
            // Cami silueti: kubbe ve iki minare
            p.color = 0xE6000000.toInt()
            val cx = w / 2f; val r = w * 0.2f
            c.drawRect(cx - r * 1.4f, ground - r * 0.9f, cx + r * 1.4f, ground, p)
            c.drawCircle(cx, ground - r * 0.9f, r, p)
            c.drawRect(cx - r * 0.06f, ground - r * 2.25f, cx + r * 0.06f, ground - r * 1.85f, p)
            for (m in listOf(-1, 1)) {
                val mx = cx + m * r * 1.9f
                c.drawRect(mx - r * 0.1f, ground - r * 3.0f, mx + r * 0.1f, ground, p)
                val cone = Path().apply { moveTo(mx - r * 0.13f, ground - r * 3.0f); lineTo(mx, ground - r * 3.5f); lineTo(mx + r * 0.13f, ground - r * 3.0f); close() }
                c.drawPath(cone, p)
                c.drawRect(mx - r * 0.16f, ground - r * 2.3f, mx + r * 0.16f, ground - r * 2.22f, p)
            }
            p.color = gold
            c.drawCircle(cx, ground - r * 2.32f, r * 0.07f, p)
        }
        p.color = 0xE6000000.toInt(); p.style = Paint.Style.FILL
        c.drawRect(0f, ground, w.toFloat(), h.toFloat(), p)
        val t = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = w * 0.075f; textAlign = Paint.Align.CENTER; typeface = Typeface.SERIF }
        c.drawText(when (a.kind) { 0 -> "لَبَّيْكَ اللّٰهُمَّ لَبَّيْكَ"; 2 -> "اَلصَّلَاةُ وَالسَّلَامُ عَلَيْكَ يَا رَسُولَ اللّٰهِ"; 3 -> "رَمَضَانُ كَرِيمٌ"; else -> "اللّٰهُ أَكْبَرُ" },
            w / 2f, ground + (h - ground) * 0.45f, t.apply { if (a.kind == 2) textSize = w * 0.05f })
        return bmp
    }

    fun apply(context: Context, bmp: Bitmap, which: Int) {
        val wm = WallpaperManager.getInstance(context)
        wm.setBitmap(bmp, null, true, which)
    }

    fun saveToGallery(context: Context, bmp: Bitmap): Boolean {
        if (Build.VERSION.SDK_INT < 29) return false
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "salahly_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Salahly")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return context.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) } ?: false
    }
}

@Composable
fun WallpaperScreen() {
    val context = LocalContext.current
    val all = remember { Wallpapers.all(context) }
    var filter by rememberSaveable { mutableStateOf(0) }
    var open by remember { mutableStateOf<Wallpaper?>(null) }
    val shown = when (filter) {
        1 -> all.filterIsInstance<Wallpaper.Verse>()
        2 -> all.filter { it is Wallpaper.Photo || it is Wallpaper.Art }
        else -> all
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(3) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tümü", "Dua ve ayet", "Kâbe ve camiler").forEachIndexed { i, l ->
                    FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(l) })
                }
            }
        }
        items(shown) { w -> WallpaperThumb(w) { open = w } }
        item(span = { GridItemSpan(3) }) {
            Text("Fotoğraflar Wikimedia Commons'tan, serbest lisanslıdır. Tasarımlar Salahly tarafından çizilir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    open?.let { w -> WallpaperSheet(w) { open = null } }
}

@Composable
private fun WallpaperThumb(w: Wallpaper, onClick: () -> Unit) {
    val context = LocalContext.current
    var bmp by remember(w) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(w) { bmp = withContext(Dispatchers.Default) { Wallpapers.render(context, w, 300, 650) } }
    Column(
        Modifier.fillMaxWidth().aspectRatio(300f / 650f).clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick),
    ) {
        bmp?.let { Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

@Composable
private fun WallpaperSheet(w: Wallpaper, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var preview by remember(w) { mutableStateOf<Bitmap?>(null) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(w) { preview = withContext(Dispatchers.Default) { Wallpapers.render(context, w, 540, 1170) } }
    fun full(): Bitmap? {
        val dm = context.resources.displayMetrics
        val width = minOf(dm.widthPixels, 1440); val height = (width * dm.heightPixels.toFloat() / dm.widthPixels).toInt()
        return Wallpapers.render(context, w, width, height)
    }
    fun run(label: String, block: (Bitmap) -> Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            val ok = withContext(Dispatchers.Default) { runCatching { full()?.let(block) ?: false }.getOrDefault(false) }
            busy = false
            Toast.makeText(context, if (ok) label else "Olmadı, tekrar deneyin", Toast.LENGTH_SHORT).show()
        }
    }
    DetailSheet(if (w is Wallpaper.Photo) w.title else "Duvar kağıdı", onDismiss = onDismiss) {
        preview?.let {
            Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth(0.62f).aspectRatio(540f / 1170f).clip(RoundedCornerShape(22.dp)).align(androidx.compose.ui.Alignment.CenterHorizontally))
        }
        if (w is Wallpaper.Photo) Text(w.credit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { run("Ana ekrana ayarlandı") { Wallpapers.apply(context, it, WallpaperManager.FLAG_SYSTEM); true } }, modifier = Modifier.weight(1f)) { Text("Ana ekran") }
            FilledTonalButton(onClick = { run("Kilit ekranına ayarlandı") { Wallpapers.apply(context, it, WallpaperManager.FLAG_LOCK); true } }, modifier = Modifier.weight(1f)) { Text("Kilit ekranı") }
        }
        FilledTonalButton(onClick = { run("İkisine de ayarlandı") { Wallpapers.apply(context, it, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK); true } }, modifier = Modifier.fillMaxWidth()) {
            Text("İkisine de ayarla", fontWeight = FontWeight.Bold)
        }
        if (Build.VERSION.SDK_INT >= 29) {
            OutlinedButton(onClick = { run("Galeriye kaydedildi (Resimler/Salahly)") { Wallpapers.saveToGallery(context, it) } }, modifier = Modifier.fillMaxWidth()) {
                Text("Galeriye kaydet")
            }
        }
    }
}
