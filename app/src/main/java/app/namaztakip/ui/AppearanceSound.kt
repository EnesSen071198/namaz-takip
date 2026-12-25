package app.namaztakip.ui

import android.app.Activity
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.namaztakip.alarm.Sounds
import app.namaztakip.ui.theme.ThemeMode
import app.namaztakip.ui.theme.ThemeStore

@Composable
fun AppearanceCard() {
    val context = LocalContext.current
    val theme by ThemeStore.theme.collectAsState()
    val mode by ThemeStore.mode.collectAsState()
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tema", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            app.namaztakip.ui.theme.AppTheme.entries.chunked(4).forEach { rowThemes ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowThemes.forEach { t ->
                    val selected = t == theme
                    val colors = (t.hero ?: listOf(0xFF1D5F8F, 0xFF0F5C45, 0xFF63B2CF)).map { Color(it) }
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { ThemeStore.set(context, t = t) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(colors))
                                .border(if (selected) 3.dp else 0.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.BottomEnd,
                        ) {
                            if (selected) Text("✓", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 4.dp))
                            Box(Modifier.padding(6.dp).size(18.dp).clip(CircleShape).background(Color(t.primary)).border(2.dp, Color.White, CircleShape))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            t.label, style = MaterialTheme.typography.labelMedium, maxLines = 1,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                repeat(4 - rowThemes.size) { Spacer(Modifier.weight(1f)) }
              }
            }
            Text("Vurgu rengi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            val accent by ThemeStore.accent.collectAsState()
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                app.namaztakip.ui.theme.Accent.entries.forEach { a ->
                    val sel = a == accent
                    val col = if (a == app.namaztakip.ui.theme.Accent.TEMA) Color(theme.accent) else Color(a.light)
                    Column(
                        Modifier.width(62.dp).clip(RoundedCornerShape(14.dp)).clickable { ThemeStore.set(context, a = a) }.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape)
                                .background(if (a == app.namaztakip.ui.theme.Accent.TEMA) Brush.sweepGradient(listOf(Color(theme.primary), col, Color(theme.primary))) else Brush.linearGradient(listOf(col, Color(a.dark))))
                                .border(if (sel) 3.dp else 0.dp, if (sel) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { if (sel) Text("✓", color = Color.White, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(4.dp))
                        Text(a.label, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Text("Görünüm", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    FilterChip(selected = mode == m, onClick = { ThemeStore.set(context, m = m) }, label = { Text(m.label) })
                }
            }
            if (theme == app.namaztakip.ui.theme.AppTheme.ZUMRUT) {
                Text("Zümrüt temada ana sayfa başlığı vakte göre gökyüzü rengini alır.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SoundCard() {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(Sounds.selected(context)) }
    var customName by remember { mutableStateOf(Sounds.customName(context)) }
    var expanded by remember { mutableStateOf(false) }
    val preview = remember { arrayOfNulls<MediaPlayer>(1) }
    DisposableEffect(Unit) { onDispose { preview[0]?.release() } }
    fun play(uri: Uri?) {
        preview[0]?.release(); preview[0] = null
        if (uri == null) return
        preview[0] = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build())
                setDataSource(context, uri); prepare(); start()
            }
        }.getOrNull()
    }
    fun choose(key: String) {
        selected = key; Sounds.select(context, key); play(Sounds.uriFor(context, key))
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        @Suppress("DEPRECATION")
        val uri = r.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI) ?: return@rememberLauncherForActivityResult
        val name = runCatching { RingtoneManager.getRingtone(context, uri)?.getTitle(context) }.getOrNull() ?: "Telefondan seçilen ses"
        Sounds.select(context, "custom", uri, name); selected = "custom"; customName = name
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { src ->
        if (src == null) return@rememberLauncherForActivityResult
        val name = Sounds.displayName(context, src) ?: "Seçtiğin ses dosyası"
        val uri = Sounds.importFile(context, src) ?: return@rememberLauncherForActivityResult
        Sounds.select(context, "custom", uri, name); selected = "custom"; customName = name; play(uri)
    }
    val options = remember { Sounds.available(context) }
    val current = if (selected == "custom") customName ?: "Telefondan seçilen ses" else options.firstOrNull { it.key == selected }?.label ?: "Telefonun bildirim sesi"

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Bildirim ve alarm sesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(current, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            if (!expanded) {
                OutlinedButton(onClick = { expanded = true }) { Text("Sesi değiştir") }
            } else {
                options.groupBy { it.group }.forEach { (group, items) ->
                    Text(group, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    items.forEach { o ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { choose(o.key) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selected == o.key, onClick = { choose(o.key) })
                            Column(Modifier.weight(1f)) {
                                Text(o.label, style = MaterialTheme.typography.bodyLarge)
                                o.credit?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                        }
                    }
                }
                Text("Kendi sesin", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { filePicker.launch(arrayOf("audio/*")) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected == "custom", onClick = null)
                    Column(Modifier.weight(1f)) {
                        Text("Dosyadan seç (mp3, m4a…)", style = MaterialTheme.typography.bodyLarge)
                        Text(if (selected == "custom" && customName != null) customName!! else "İndirdiğin herhangi bir ezan kaydını kullanabilirsin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                        picker.launch(
                            Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Vakit sesi seç")
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        )
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = false, onClick = null)
                    Column(Modifier.weight(1f)) {
                        Text("Telefonun zil seslerinden seç", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Row {
                    TextButton(onClick = { preview[0]?.release(); preview[0] = null }) { Text("Önizlemeyi durdur") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { preview[0]?.release(); preview[0] = null; expanded = false }) { Text("Tamam") }
                }
                Text(
                    "Ezan kayıtları vakit bildiriminde yaklaşık 45 saniye çalar. Alarmda kapatılana kadar tekrar eder.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
