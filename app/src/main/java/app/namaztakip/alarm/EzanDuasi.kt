package app.namaztakip.alarm

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import app.namaztakip.R
import app.namaztakip.data.Vakit
import java.util.Locale

/**
 * Ezandan sonra ezan duası.
 * Vakit bildirimi (ezan sesi) bittikten sonra duayı telefonun Arapça ses motoruyla okur.
 * Kaynak: Buhârî, Ezân 8.
 */
object EzanDuasi {
    const val AR = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ."
    const val OKUNUS = "Allâhümme rabbe hâzihi'd-da'veti't-tâmmeti ve's-salâti'l-kâimeti, âti Muhammedeni'l-vesîlete ve'l-fadîlete, ve'b'ashü makâmen mahmûdeni'llezî vaadteh."
    const val MEAL = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Hz. Muhammed'e vesîleyi ve fazileti ver. Onu, kendisine vaat ettiğin makâm-ı mahmûda ulaştır."
    const val KAYNAK = "Buhârî, Ezân 8"

    private fun prefs(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE)
    /** Sesli okuma (telefonun ses motoru). Varsayılan kapalı. */
    fun enabled(c: Context) = prefs(c).getBoolean("ezan_duasi_ses", false)
    fun setEnabled(c: Context, on: Boolean) = prefs(c).edit().putBoolean("ezan_duasi_ses", on).apply()
    /** Vakit bildiriminin altında ezan duası metni. Varsayılan açık. */
    fun textEnabled(c: Context) = prefs(c).getBoolean("ezan_duasi_metin", true)
    fun setTextEnabled(c: Context, on: Boolean) = prefs(c).edit().putBoolean("ezan_duasi_metin", on).apply()

    /**
     * Ses motoruna gidecek Arapçayı düzeltir (ekrandaki yazı değişmez).
     * Türk mushaf imlasında kelime başındaki elif hemzesiz yazılır (اَ اِ اُ); ses motoru bunu
     * "elif" harfi diye ya da sessiz okuyor. Hemzeli yazıma çeviririz (أَ إِ أُ), okunuş aynı kalır.
     * Kur'an'daki küçük durak/okuma işaretleri (۪ ۟ ٓ gibi) motoru şaşırttığı için atılır.
     */
    fun forTts(text: String): String {
        var t = text.replace(Regex("[\u06D6-\u06ED\u0653]"), "")
        t = t.replace(Regex("(^|[^\u0621-\u064A])\u0627(\u0651?)\u064E")) { m -> m.groupValues[1] + "\u0623" + m.groupValues[2] + "\u064E" }
        t = t.replace(Regex("(^|[^\u0621-\u064A])\u0627(\u0651?)\u0650")) { m -> m.groupValues[1] + "\u0625" + m.groupValues[2] + "\u0650" }
        t = t.replace(Regex("(^|[^\u0621-\u064A])\u0627(\u0651?)\u064F")) { m -> m.groupValues[1] + "\u0623" + m.groupValues[2] + "\u064F" }
        // Tek başına elif harfi: adını söylesin.
        if (t.trim() == "\u0627") t = "أَلِفْ"
        return t
    }

    // ---- Arapça ses seçimi ----
    const val GOOGLE_TTS = "com.google.android.tts"
    /** Google ses motoru kuruluysa onu kullan (Samsung motorunda Arapça ses çoğu zaman yok). */
    fun engine(c: Context): String? = runCatching { c.packageManager.getPackageInfo(GOOGLE_TTS, 0); GOOGLE_TTS }.getOrNull()
    fun newTts(c: Context, onInit: (Int) -> Unit): TextToSpeech = TextToSpeech(c.applicationContext, { onInit(it) }, engine(c))
    fun voiceName(c: Context): String? = prefs(c).getString("ar_voice", null)
    fun setVoiceName(c: Context, name: String) = prefs(c).edit().putString("ar_voice", name).apply()

    fun arVoices(t: TextToSpeech): List<android.speech.tts.Voice> =
        runCatching { t.voices.orEmpty().filter { it.locale.language == "ar" } }.getOrDefault(emptyList())
            .sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.name }))

    /** Google Arapça sesleri: arc ve arz kadın, ard ve are erkek. */
    fun isMale(v: android.speech.tts.Voice): Boolean? {
        val n = v.name.lowercase()
        return when {
            "ard" in n || "are" in n || ("male" in n && "female" !in n) -> true
            "arc" in n || "arz" in n || "female" in n -> false
            else -> null
        }
    }
    fun voiceLabel(v: android.speech.tts.Voice, i: Int): String {
        val n = v.name.lowercase()
        val base = when {
            "ard" in n -> "Erkek sesi 1"; "are" in n -> "Erkek sesi 2"
            "arc" in n -> "Kadın sesi 1"; "arz" in n -> "Kadın sesi 2"
            else -> "Ses ${i + 1}"
        }
        return base + if (v.isNetworkConnectionRequired) " (internetle)" else ""
    }

    /** Arapçayı açar ve seçili sesi (seçilmediyse ilk erkek sesi) kurar. Arapça yoksa false. */
    fun applyArabic(c: Context, t: TextToSpeech): Boolean {
        val ar = listOf("ar-SA", "ar", "ar-EG").any { tag ->
            runCatching { t.setLanguage(Locale.forLanguageTag(tag)) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
        }
        if (!ar) return false
        val vs = arVoices(t)
        val want = voiceName(c)?.let { n -> vs.firstOrNull { it.name == n } }
            ?: vs.firstOrNull { isMale(it) == true && !it.isNetworkConnectionRequired }
            ?: vs.firstOrNull { isMale(it) == true }
        if (want != null) runCatching { t.voice = want }
        return true
    }

    /** Seçili bildirim sesinin süresi (ms); ezan bitince dua başlasın diye. */
    fun soundLengthMs(c: Context): Long {
        val uri = Sounds.uriFor(c, Sounds.selected(c)) ?: return 1500
        if (Sounds.selected(c) == "default") return 4000
        return runCatching {
            val r = MediaMetadataRetriever()
            r.setDataSource(c, uri)
            val d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            r.release()
            d
        }.getOrNull()?.coerceIn(1000, 6 * 60_000L) ?: 4000
    }

    /** Vakit girdiğinde çağrılır. Telefon sessiz/titreşimdeyse okumaz. */
    fun start(c: Context, v: Vakit, delayMs: Long) {
        if (!enabled(c) || !v.isPrayer) return
        val am = c.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        val i = Intent(c, EzanDuasiService::class.java).putExtra("delay", delayMs).putExtra("vakit", v.label)
        runCatching { androidx.core.content.ContextCompat.startForegroundService(c, i) }
    }

    /** Ayarlardaki "Dinle" düğmesi için hemen okur. */
    fun test(c: Context) {
        val i = Intent(c, EzanDuasiService::class.java).putExtra("delay", 0L).putExtra("vakit", "")
        runCatching { androidx.core.content.ContextCompat.startForegroundService(c, i) }
    }
}

class EzanDuasiService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var started = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { finish(); return START_NOT_STICKY }
        if (started) return START_NOT_STICKY
        started = true
        val delay = intent?.getLongExtra("delay", 0L) ?: 0L
        val vakit = intent?.getStringExtra("vakit").orEmpty()
        ensureChannel()
        val stop = PendingIntent.getService(this, 77, Intent(this, EzanDuasiService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(if (vakit.isEmpty()) "Ezan duası" else "Ezan duası · $vakit")
            .setContentText(EzanDuasi.OKUNUS)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${EzanDuasi.AR}\n\n${EzanDuasi.OKUNUS}\n\n${EzanDuasi.MEAL}\n(${EzanDuasi.KAYNAK})"))
            .setOngoing(true)
            .setSilent(true)
            .addAction(0, "Durdur", stop)
            .build()
        val ok = runCatching {
            ServiceCompat.startForeground(this, ID, n,
                if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0)
        }.isSuccess
        if (!ok) { stopSelf(); return START_NOT_STICKY }
        handler.postDelayed({ speak() }, delay + 1500)
        // Güvenlik: ne olursa olsun en geç 8 dk sonra kapan.
        handler.postDelayed({ finish() }, delay + 8 * 60_000L)
        return START_NOT_STICKY
    }

    private fun speak() {
        tts = EzanDuasi.newTts(applicationContext) { status -> onTtsInit(status) }
    }

    private fun onTtsInit(status: Int) {
        val t = tts ?: return
        if (status != TextToSpeech.SUCCESS) { finish(); return }
        val ar = EzanDuasi.applyArabic(applicationContext, t)
        if (!ar) runCatching { t.setLanguage(Locale.forLanguageTag("tr-TR")) }
        t.setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        )
        t.setSpeechRate(if (ar) 0.75f else 0.85f)
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { handler.postDelayed({ finish() }, 800) }
            @Deprecated("") override fun onError(utteranceId: String?) { handler.post { finish() } }
        })
        t.speak(if (ar) EzanDuasi.forTts(EzanDuasi.AR) else EzanDuasi.OKUNUS, TextToSpeech.QUEUE_FLUSH, null, "ezan_duasi")
    }

    private fun finish() {
        handler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop(); tts?.shutdown() }
        tts = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        runCatching { tts?.shutdown() }
        super.onDestroy()
    }

    @SuppressLint("WrongConstant")
    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL) == null)
                nm.createNotificationChannel(NotificationChannel(CHANNEL, "Ezan duası", NotificationManager.IMPORTANCE_LOW).apply { setSound(null, null) })
        }
    }

    companion object {
        const val CHANNEL = "ezan_duasi"
        const val ID = 4242
        const val ACTION_STOP = "app.namaztakip.EZAN_DUASI_STOP"
    }
}
