package app.namaztakip.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

data class Zikir(val key: String, val name: String, val arabic: String, val meaning: String, val target: Int)

object Zikirler {
    val list = listOf(
        Zikir("subhan", "Sübhânallâh", "سُبْحَانَ اللّٰهِ", "Allah her türlü eksiklikten uzaktır.", 33),
        Zikir("hamd", "Elhamdülillâh", "اَلْحَمْدُ لِلّٰهِ", "Hamd Allah'a mahsustur.", 33),
        Zikir("tekbir", "Allâhu Ekber", "اَللّٰهُ أَكْبَرُ", "Allah en büyüktür.", 33),
        Zikir("tevhid", "Lâ ilâhe illallâh", "لَا إِلٰهَ إِلَّا اللّٰهُ", "Allah'tan başka ilah yoktur.", 100),
        Zikir("istigfar", "Estağfirullâh", "أَسْتَغْفِرُ اللّٰهَ", "Allah'tan bağışlanma dilerim.", 100),
        Zikir("salavat", "Salavât", "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ", "Allah'ım, Muhammed'e salât eyle.", 100),
        Zikir("bihamdihi", "Sübhânallâhi ve bihamdihî", "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ", "Allah'ı hamd ile tesbih ederim.", 100),
        Zikir("havkale", "Lâ havle velâ kuvvete illâ billâh", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ", "Güç ve kuvvet ancak Allah'ındır.", 100),
        Zikir("serbest", "Serbest sayaç", "📿", "Dilediğin zikri say.", 0),
    )
    /** Namazdan sonra tesbihat: 33 + 33 + 33, sırayla otomatik geçer. */
    val tesbihat = listOf("subhan", "hamd", "tekbir")
}

private class ZikirStore(context: Context) {
    private val p = context.getSharedPreferences("zikir", Context.MODE_PRIVATE)
    var selected: String get() = p.getString("sel", "tesbihat")!!; set(v) = p.edit().putString("sel", v).apply()
    fun count(key: String) = p.getInt("c_$key", 0)
    fun setCount(key: String, v: Int) = p.edit().putInt("c_$key", v).apply()
    fun target(z: Zikir) = p.getInt("t_${z.key}", z.target)
    fun setTarget(key: String, v: Int) = p.edit().putInt("t_$key", v).apply()
    fun today(): Int = if (p.getString("day", "") == LocalDate.now().toString()) p.getInt("today", 0) else 0
    fun total(): Int = p.getInt("total", 0)
    fun add(delta: Int) {
        p.edit().putString("day", LocalDate.now().toString())
            .putInt("today", (today() + delta).coerceAtLeast(0))
            .putInt("total", (total() + delta).coerceAtLeast(0)).apply()
    }
    var vibrate: Boolean get() = p.getBoolean("vib", true); set(v) = p.edit().putBoolean("vib", v).apply()
    var keepOn: Boolean get() = p.getBoolean("keep", true); set(v) = p.edit().putBoolean("keep", v).apply()
}

private fun longBuzz(context: Context) {
    val v = if (Build.VERSION.SDK_INT >= 31) (context.getSystemService(VibratorManager::class.java))?.defaultVibrator
    else @Suppress("DEPRECATION") context.getSystemService(Vibrator::class.java)
    runCatching { v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 120, 80, 260), -1)) }
}

@Composable
fun ZikirScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    val store = remember { ZikirStore(context) }
    var sel by remember { mutableStateOf(store.selected) }
    val isTesbihat = sel == "tesbihat"
    var step by remember { mutableIntStateOf(0) } // tesbihat adımı
    val z = Zikirler.list.first { it.key == (if (isTesbihat) Zikirler.tesbihat[step] else sel) }
    val countKey = if (isTesbihat) "tesbihat_$step" else z.key
    var count by remember(countKey) { mutableIntStateOf(store.count(countKey)) }
    var target by remember(z.key, isTesbihat) { mutableIntStateOf(if (isTesbihat) 33 else store.target(z)) }
    var today by remember { mutableIntStateOf(store.today()) }
    var vibrate by remember { mutableStateOf(store.vibrate) }
    var keepOn by remember { mutableStateOf(store.keepOn) }
    var lastDone by remember { mutableStateOf(false) }

    DisposableEffect(keepOn) {
        view.keepScreenOn = keepOn
        onDispose { view.keepScreenOn = false }
    }

    fun set(v: Int) { count = v; store.setCount(countKey, v) }
    fun tap() {
        set(count + 1); store.add(1); today = store.today()
        val reached = target > 0 && count % target == 0
        if (vibrate) { if (reached) longBuzz(context) else view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
        if (reached && isTesbihat) {
            if (step < Zikirler.tesbihat.lastIndex) { store.setCount("tesbihat_${step + 1}", 0); step++ } else lastDone = true
        }
    }
    fun select(key: String) {
        sel = key; store.selected = key; step = 0; lastDone = false
        if (key == "tesbihat") Zikirler.tesbihat.indices.forEach { store.setCount("tesbihat_$it", 0) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Zikir seçimi
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = isTesbihat, onClick = { select("tesbihat") }, label = { Text("Namaz tesbihatı") })
            Zikirler.list.forEach { item ->
                FilterChip(selected = sel == item.key, onClick = { select(item.key) }, label = { Text(item.name) })
            }
        }

        // Zikir kartı
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0E7C86), Color(0xFF07434A)))).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isTesbihat) Text("Tesbihat · ${step + 1}/3", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
            Text(z.arabic, color = Color.White, fontSize = 34.sp, textAlign = TextAlign.Center)
            Text(z.name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(z.meaning, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }

        // Büyük sayaç butonu
        val src = remember { MutableInteractionSource() }
        val pressed by src.collectIsPressedAsState()
        val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(stiffness = 900f), label = "s")
        val progress = if (target > 0) (count % target).toFloat() / target else 0f
        val p by animateFloatAsState(if (target > 0 && count > 0 && count % target == 0) 1f else progress, label = "p")
        val ringBase = MaterialTheme.colorScheme.surfaceContainerHighest
        Box(
            Modifier.size(270.dp).scale(scale).clip(CircleShape)
                .clickable(interactionSource = src, indication = null) { tap() },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2
                val arc = Size(size.width - stroke, size.height - stroke)
                drawCircle(Brush.radialGradient(listOf(Color(0xFF15A3A8), Color(0xFF0A5A60))), radius = size.minDimension / 2 - stroke * 1.6f)
                drawArc(ringBase, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(stroke))
                drawArc(
                    Brush.sweepGradient(listOf(Color(0xFFF3DDA0), Color(0xFFF2C45A), Color(0xFFF3DDA0))),
                    -90f, 360f * p, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count.toString(), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light)
                Text(
                    when {
                        lastDone -> "Tesbihat tamam, kabul olsun"
                        target > 0 -> "Hedef $target · ${count / target + 1}. tur"
                        else -> "Dokun ve say"
                    },
                    color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        // Hedef seçimi (tesbihatta sabit 33)
        if (!isTesbihat) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(33, 99, 100, 500, 1000, 0).forEach { t ->
                    FilterChip(
                        selected = target == t,
                        onClick = { target = t; store.setTarget(z.key, t) },
                        label = { Text(if (t == 0) "Sınırsız" else "$t") },
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { if (count > 0) { set(count - 1); store.add(-1); today = store.today() } }) { Text("− Geri al") }
            OutlinedButton(onClick = {
                if (isTesbihat) select("tesbihat") else set(0)
            }) { Text("Sıfırla") }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Bugün", today.toString(), Modifier.weight(1f))
            StatBox("Toplam", store.total().toString(), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vibrate, onClick = { vibrate = !vibrate; store.vibrate = vibrate }, label = { Text("Titreşim") })
            FilterChip(selected = keepOn, onClick = { keepOn = !keepOn; store.keepOn = keepOn }, label = { Text("Ekran açık kalsın") })
        }
        Text(
            "Her dokunuşta hafif, hedefe ulaşınca uzun titrer. Sayaçlar kaydedilir; uygulamayı kapatsan da kaldığın yerden devam edersin.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

