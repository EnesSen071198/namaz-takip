package app.namaztakip.ui

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** Telefonun metin okuma motoruyla Arapça seslendirme (Elif-Bâ ve Elif cüzü için). */
class ArabicSpeaker(private val context: Context) {
    private var ready = false
    private var arabic = false
    private val tts = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
        if (ready) arabic = pickArabic()
    }

    private fun pickArabic(): Boolean {
        for (loc in listOf(Locale.forLanguageTag("ar-SA"), Locale.forLanguageTag("ar"), Locale.forLanguageTag("ar-EG"))) {
            val r = runCatching { tts.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (r >= TextToSpeech.LANG_AVAILABLE) return true
        }
        return false
    }

    fun speak(text: String) {
        if (!ready) {
            Toast.makeText(context, "Ses motoru hazırlanıyor, bir saniye sonra tekrar dokun", Toast.LENGTH_SHORT).show()
            return
        }
        if (!arabic) arabic = pickArabic()
        if (!arabic) {
            Toast.makeText(context, "Telefonda Arapça ses paketi yok. Ayarlar > Metin okuma'dan Arapça sesi indir.", Toast.LENGTH_LONG).show()
            runCatching {
                context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return
        }
        tts.setSpeechRate(0.7f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "salahly")
    }

    fun shutdown() = runCatching { tts.stop(); tts.shutdown() }
}

@Composable
fun rememberArabicSpeaker(): ArabicSpeaker {
    val context = LocalContext.current
    val speaker = remember { ArabicSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    return speaker
}
