package app.namaztakip.ui

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.namaztakip.alarm.EzanDuasi
import java.util.Locale

/** Ezan duası ve Arapça okumalar için ses seçimi (erkek / kadın). Dokununca duanın başını okur. */
@Composable
fun ArabicVoicePicker() {
    val context = LocalContext.current
    var voices by remember { mutableStateOf<List<Voice>?>(null) }
    var selected by remember { mutableStateOf(EzanDuasi.voiceName(context)) }
    val holder = remember { arrayOfNulls<TextToSpeech>(1) }
    DisposableEffect(Unit) {
        holder[0] = EzanDuasi.newTts(context) { st ->
            val t = holder[0]
            voices = if (st == TextToSpeech.SUCCESS && t != null) {
                EzanDuasi.applyArabic(context, t)
                if (selected == null) selected = runCatching { t.voice?.name }.getOrNull()?.takeIf { n -> EzanDuasi.arVoices(t).any { it.name == n } }
                EzanDuasi.arVoices(t)
            } else emptyList()
        }
        onDispose { runCatching { holder[0]?.stop(); holder[0]?.shutdown() } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Okuyan ses", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        val vs = voices
        when {
            vs == null -> Text("Sesler yükleniyor...", style = MaterialTheme.typography.bodySmall)
            vs.isEmpty() -> {
                Text(
                    "Telefonda Arapça ses yok, bu yüzden dua Türkçe sesle okunur. Google Konuşma Hizmetleri'ni kurup Arapça ses paketini indirirsen Arapça erkek sesiyle okunur.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${EzanDuasi.GOOGLE_TTS}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }) { Text("Google sesini kur") }
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }) { Text("Arapça paketi") }
                }
            }
            else -> {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    vs.forEachIndexed { i, v ->
                        FilterChip(selected = selected == v.name, onClick = {
                            selected = v.name; EzanDuasi.setVoiceName(context, v.name)
                            holder[0]?.let { t ->
                                runCatching { t.setLanguage(Locale.forLanguageTag("ar")); t.voice = v; t.setSpeechRate(0.75f) }
                                t.speak("اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ", TextToSpeech.QUEUE_FLUSH, null, "voice_test")
                            }
                        }, label = { Text(EzanDuasi.voiceLabel(v, i)) })
                    }
                }
                Text("Bir sese dokun, dinle, beğendiğin seçili kalsın. Ezan duası, bütün dualar, Kur'an Öğreniyorum ve Elif-Bâ aynı sesi kullanır.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
