package app.namaztakip.content

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

@Serializable data class FAyah(val n: Int, val g: Int, val p: Int, val j: Int, val ar: String, val tr: String = "", val fn: String? = null, val ok: String? = null)
@Serializable data class FSurah(val no: Int, val ar: String, val en: String, val type: String, val ayahs: List<FAyah>)
@Serializable data class FMeal(val key: String? = null, val title: String? = null, val version: String? = null)
@Serializable data class FQuran(val meal: FMeal? = null, val surahs: List<FSurah>)

/** Kur'an'ın tamamı: Arapça (Tanzil, Osmanî hat), QuranEnc meali, Türkçe okunuş, sayfa ve cüz. */
object Mushaf {
    const val PAGES = 604

    val names = listOf(
        "Fâtiha", "Bakara", "Âl-i İmrân", "Nisâ", "Mâide", "En'âm", "A'râf", "Enfâl", "Tevbe", "Yûnus",
        "Hûd", "Yûsuf", "Ra'd", "İbrâhim", "Hicr", "Nahl", "İsrâ", "Kehf", "Meryem", "Tâhâ",
        "Enbiyâ", "Hac", "Mü'minûn", "Nûr", "Furkân", "Şuarâ", "Neml", "Kasas", "Ankebût", "Rûm",
        "Lokmân", "Secde", "Ahzâb", "Sebe'", "Fâtır", "Yâsîn", "Sâffât", "Sâd", "Zümer", "Mü'min",
        "Fussilet", "Şûrâ", "Zuhruf", "Duhân", "Câsiye", "Ahkâf", "Muhammed", "Fetih", "Hucurât", "Kâf",
        "Zâriyât", "Tûr", "Necm", "Kamer", "Rahmân", "Vâkıa", "Hadîd", "Mücâdele", "Haşr", "Mümtehine",
        "Saf", "Cuma", "Münâfikûn", "Teğâbün", "Talâk", "Tahrîm", "Mülk", "Kalem", "Hâkka", "Meâric",
        "Nûh", "Cin", "Müzzemmil", "Müddessir", "Kıyâme", "İnsân", "Mürselât", "Nebe'", "Nâziât", "Abese",
        "Tekvîr", "İnfitâr", "Mutaffifîn", "İnşikâk", "Bürûc", "Târık", "A'lâ", "Ğâşiye", "Fecr", "Beled",
        "Şems", "Leyl", "Duhâ", "İnşirâh", "Tîn", "Alak", "Kadr", "Beyyine", "Zilzâl", "Âdiyât",
        "Kâria", "Tekâsür", "Asr", "Hümeze", "Fîl", "Kureyş", "Mâûn", "Kevser", "Kâfirûn", "Nasr",
        "Tebbet", "İhlâs", "Felak", "Nâs",
    )
    fun name(no: Int) = names.getOrNull(no - 1) ?: "$no. sûre"

    @Volatile private var data: FQuran? = null
    fun cached() = data

    suspend fun load(c: Context): FQuran? = data ?: withContext(Dispatchers.IO) {
        synchronized(this@Mushaf) {
            data ?: runCatching {
                val text = c.assets.open("quran/full.json").bufferedReader().use { it.readText() }
                Json { ignoreUnknownKeys = true }.decodeFromString(FQuran.serializer(), text)
            }.getOrNull().also { data = it }
        }
    }

    fun surah(no: Int) = data?.surahs?.getOrNull(no - 1)

    /** Tanzil'in bilimsel okunuşunu sade Türkçe harflere çevirir (ḳ→k, ḥ→h ...). */
    fun okunus(s: String?): String {
        if (s.isNullOrBlank()) return ""
        val m = mapOf('ḳ' to "k", 'ḥ' to "h", 'ḫ' to "h", 'ẕ' to "z", 'ż' to "z", 'ṭ' to "t", 'ṣ' to "s", 'ḍ' to "d",
            'ġ' to "ğ", '`' to "'", 'Ḳ' to "K", 'Ḥ' to "H", 'Ḫ' to "H", 'Ṣ' to "S", 'Ṭ' to "T", 'Ḍ' to "D", 'Ż' to "Z", 'Ẕ' to "Z")
        val b = StringBuilder()
        for (ch in s) b.append(m[ch] ?: ch)
        return b.toString().replaceFirstChar { it.titlecase(java.util.Locale.forLanguageTag("tr")) }
    }

    fun firstAyahOfPage(p: Int): Pair<Int, Int>? {
        val d = data ?: return null
        for (s in d.surahs) for (a in s.ayahs) if (a.p >= p) return s.no to a.n
        return null
    }
    fun firstAyahOfJuz(j: Int): Pair<Int, Int>? {
        val d = data ?: return null
        for (s in d.surahs) for (a in s.ayahs) if (a.j == j) return s.no to a.n
        return null
    }
}

/** Okuma takibi: kaldığın yer ve hatim. */
object Hatim {
    private fun p(c: Context) = c.getSharedPreferences("hatim", Context.MODE_PRIVATE)

    fun lastSurah(c: Context) = p(c).getInt("last_s", 0)
    fun lastAyah(c: Context) = p(c).getInt("last_a", 1)
    fun saveLast(c: Context, s: Int, a: Int) = p(c).edit().putInt("last_s", s).putInt("last_a", a).apply()

    fun readPages(c: Context): BooleanArray {
        val str = p(c).getString("pages", "") ?: ""
        return BooleanArray(Mushaf.PAGES) { i -> str.getOrNull(i) == '1' }
    }
    fun count(c: Context) = readPages(c).count { it }
    fun isRead(c: Context, page: Int) = readPages(c).getOrElse(page - 1) { false }
    fun markPage(c: Context, page: Int, read: Boolean = true) {
        val arr = readPages(c)
        if (page !in 1..Mushaf.PAGES || arr[page - 1] == read) return
        arr[page - 1] = read
        val today = LocalDate.now().toString()
        val e = p(c).edit()
        if (read) e.putInt("d_$today", todayCount(c) + 1)
        if (read && arr.all { it }) {
            e.putInt("done", completed(c) + 1).putString("pages", "").putString("start", today)
        } else e.putString("pages", arr.joinToString("") { if (it) "1" else "0" })
        if (p(c).getString("start", null) == null) e.putString("start", today)
        e.apply()
    }
    /** Okunan sûreler (114 karakterlik 0/1 dizisi). Hatimden bağımsız, sıfırlanmaz. */
    fun readSurahs(c: Context): Set<Int> {
        val str = p(c).getString("surahs", "") ?: ""
        return (1..114).filter { str.getOrNull(it - 1) == '1' }.toSet()
    }
    fun isSurahRead(c: Context, no: Int) = no in readSurahs(c)
    /** Sûreyi okundu işaretler; sûreye tamamen ait sayfalar hatimde de okundu sayılır. */
    fun markSurah(c: Context, s: FSurah, read: Boolean) {
        val set = readSurahs(c).toMutableSet()
        if (read) set += s.no else set -= s.no
        p(c).edit().putString("surahs", (1..114).joinToString("") { if (it in set) "1" else "0" })
            .putString("surah_date_${s.no}", if (read) LocalDate.now().toString() else null).apply()
        if (read) {
            val all = Mushaf.cached()
            val pages = s.ayahs.map { it.p }.distinct()
            pages.forEach { pg ->
                val others = all?.surahs?.any { o -> o.no != s.no && o.ayahs.any { it.p == pg } } ?: true
                if (!others) markPage(c, pg, true)
            }
        }
    }
    /** Cüzde kalınan sayfa (0 = başlanmadı). */
    fun juzPage(c: Context, j: Int) = p(c).getInt("juz_$j", 0)
    /** Cüzde [from]..[page] arası okundu, sonrası okunmadı sayılır. */
    fun setJuzPage(c: Context, j: Int, from: Int, to: Int, page: Int) {
        p(c).edit().putInt("juz_$j", page).apply()
        for (pg in from..to) markPage(c, pg, pg <= page)
    }
    fun surahDate(c: Context, no: Int): String? = p(c).getString("surah_date_$no", null)

    fun firstUnread(c: Context): Int = readPages(c).indexOfFirst { !it }.let { if (it < 0) 1 else it + 1 }
    fun todayCount(c: Context) = p(c).getInt("d_${LocalDate.now()}", 0)
    fun completed(c: Context) = p(c).getInt("done", 0)
    fun targetDays(c: Context) = p(c).getInt("target", 0)
    fun start(c: Context): LocalDate = p(c).getString("start", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
    fun setTarget(c: Context, days: Int) = p(c).edit().putInt("target", days).putString("start", LocalDate.now().toString()).apply()
    fun reset(c: Context) = p(c).edit().putString("pages", "").putString("start", LocalDate.now().toString()).apply()

    /** Hedefe yetişmek için bugün okunması gereken sayfa. */
    fun dailyGoal(c: Context): Int {
        val t = targetDays(c); if (t <= 0) return 0
        val left = Mushaf.PAGES - count(c) + todayCount(c)
        val daysLeft = (t - java.time.temporal.ChronoUnit.DAYS.between(start(c), LocalDate.now()).toInt()).coerceAtLeast(1)
        return ((left + daysLeft - 1) / daysLeft).coerceAtLeast(1)
    }
}

/** Ayet sesleri: uygulamada gömülüyse oradan, değilse internetten indirip telefona kaydeder. */
object QuranAudio {
    private var assetNames: Set<String>? = null
    private fun assets(c: Context) = assetNames ?: (c.assets.list("quran/audio")?.toSet() ?: emptySet()).also { assetNames = it }

    fun asset(c: Context, surah: Int, ayah: Int): String? {
        val special = when {
            surah == 2 && ayah == 255 -> "2255_1.mp3"
            surah == 2 && ayah == 285 -> "2285_1.mp3"
            surah == 2 && ayah == 286 -> "2285_2.mp3"
            else -> "${surah}_$ayah.mp3"
        }
        return if (special in assets(c)) "quran/audio/$special" else null
    }

    private fun dir(c: Context) = File(c.filesDir, "quran_audio").apply { mkdirs() }
    fun cachedFile(c: Context, g: Int) = File(dir(c), "$g.mp3").takeIf { it.exists() && it.length() > 1000 }

    /** Ayetin sesini indirir; ilk kaynak açılmazsa ikinci kaynağı (EveryAyah, aynı kıraat) dener. */
    private val locks = java.util.concurrent.ConcurrentHashMap<Int, kotlinx.coroutines.sync.Mutex>()

    /**
     * Aynı ayet aynı anda iki kez indirilmez: önceden indirme sürerken oynatıcı da aynı ayeti isterse
     * (Kâria gibi kısa ayetlerde olur) ikisi aynı geçici dosyaya yazıp sesi bozuyordu. Artık ikinci istek birincinin bitmesini bekler.
     */
    suspend fun download(c: Context, g: Int): File? = locks.getOrPut(g) { kotlinx.coroutines.sync.Mutex() }.let { m ->
        m.withLock { downloadLocked(c, g) }
    }

    private suspend fun downloadLocked(c: Context, g: Int): File? = withContext(Dispatchers.IO) {
        cachedFile(c, g)?.let { return@withContext it }
        val f = File(dir(c), "$g.mp3")
        val (s, n) = Mushaf.cached()?.surahs?.firstNotNullOfOrNull { su -> su.ayahs.firstOrNull { it.g == g }?.let { su.no to it.n } } ?: (0 to 0)
        val urls = buildList {
            add("https://cdn.islamic.network/quran/audio/64/ar.alafasy/$g.mp3")
            if (s > 0) add("https://everyayah.com/data/Alafasy_64kbps/%03d%03d.mp3".format(s, n))
        }
        for (u in urls) repeat(2) {
            val ok = runCatching {
                val tmp = File(dir(c), "$g.tmp")
                val con = URL(u).openConnection() as HttpURLConnection
                con.connectTimeout = 15000; con.readTimeout = 30000; con.instanceFollowRedirects = true
                con.setRequestProperty("User-Agent", "Salahly")
                if (con.responseCode != 200) error("HTTP ${con.responseCode}")
                con.inputStream.use { inp -> tmp.outputStream().use { inp.copyTo(it) } }
                if (tmp.length() < 1000) { tmp.delete(); error("short") }
                tmp.renameTo(f)
            }.getOrDefault(false)
            if (ok && f.exists()) return@withContext f
        }
        null
    }

    fun cacheSizeMb(c: Context) = (dir(c).listFiles()?.sumOf { it.length() } ?: 0L) / (1024 * 1024)
    fun clear(c: Context) { dir(c).listFiles()?.forEach { it.delete() } }
}
