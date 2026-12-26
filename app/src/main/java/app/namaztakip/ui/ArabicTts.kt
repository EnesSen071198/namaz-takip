package app.namaztakip.ui

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Çocuk Köşesi seslendirmesi.
 * - Kur'an'dan okunan yerler (Besmele, Fâtiha, İhlâs) gerçek hâfız kaydından (Mişârî Râşid el-Afâsî) çalınır.
 * - Harf adları ve hece okunuşları, Türkiye'deki Elif-Bâ öğretimindeki gibi ("Elif", "Be", "be bi bü")
 *   telefonun Türkçe ses motoruyla okunur. Arapça motor harfleri farklı adlarla (bâ, tâ...) okuduğu için kullanılmaz.
 */
class ArabicSpeaker(private val context: Context) {
    private var ready = false
    private var player: MediaPlayer? = null
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status -> onInit(status) }

    private fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) runCatching { tts.setLanguage(Locale.forLanguageTag("tr-TR")) }
    }

    /** Okunuşu Türkçe motorla söyler. */
    fun speak(text: String) {
        stopPlayer()
        if (!ready) {
            Toast.makeText(context, "Ses motoru hazırlanıyor, bir saniye sonra tekrar dokun", Toast.LENGTH_SHORT).show()
            return
        }
        val r = runCatching { tts.setLanguage(Locale.forLanguageTag("tr-TR")) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (r < TextToSpeech.LANG_AVAILABLE) {
            Toast.makeText(context, "Telefonda Türkçe ses paketi yok. Ayarlar > Metin okuma'dan Türkçe sesi indir.", Toast.LENGTH_LONG).show()
            runCatching { context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            return
        }
        tts.setSpeechRate(0.8f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "salahly")
    }

    /** Uygulamadaki Kur'an kaydını çalar (ör. "quran/audio/112_1.mp3"). */
    fun play(asset: String) {
        runCatching { tts.stop() }
        stopPlayer()
        player = runCatching {
            MediaPlayer().apply {
                context.assets.openFd(asset).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                setOnCompletionListener { stopPlayer() }
                prepare(); start()
            }
        }.getOrNull()
    }

    private fun stopPlayer() { player?.release(); player = null }

    fun shutdown() = runCatching { stopPlayer(); tts.stop(); tts.shutdown() }
}

@Composable
fun rememberArabicSpeaker(): ArabicSpeaker {
    val context = LocalContext.current
    val speaker = remember { ArabicSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    return speaker
}
