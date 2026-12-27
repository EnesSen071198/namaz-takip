package app.namaztakip.ui

import androidx.compose.ui.layout.layout
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.namaztakip.content.EsmaulHusna
import app.namaztakip.data.AppSettings
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
import app.namaztakip.ui.theme.Brand
import app.namaztakip.ui.theme.CountdownStyle
import app.namaztakip.ui.theme.icon
import app.namaztakip.ui.theme.skyFor
import app.namaztakip.ui.theme.tint
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val trLocale = Locale.forLanguageTag("tr-TR")

@Composable
fun HomeScreen(
    vm: MainViewModel,
    settings: AppSettings,
    onLocation: () -> Unit,
    onSettings: () -> Unit,
    onNavigate: (Tab, ExploreSection?) -> Unit = { _, _ -> },
) {
    val history by vm.history.collectAsState()
    val streak = remember(history) { computeStats(history).streak }
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
    val prayed by vm.prayedToday.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    val today = days.firstOrNull { it.date == LocalDate.now().toString() }
    val next = Repository.nextEvent(days, now)
    val prev = Repository.previousTime(days, now)
    val current = today?.let { Repository.currentVakit(it, now) }

    val simpleHome by app.namaztakip.ui.theme.ThemeStore.simpleHome.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Hero(
                place = settings.placeLabel,
                day = today ?: next?.day,
                current = current,
                nextVakit = next?.vakit,
                nextTime = next?.let { it.day.timeText(it.vakit) },
                remaining = next?.let { Duration.between(now, it.time).coerceAtLeast(Duration.ZERO) },
                progress = if (next != null && prev != null) {
                    val total = Duration.between(prev, next.time).seconds.toFloat()
                    val done = Duration.between(prev, now).seconds.toFloat()
                    if (total > 0) (done / total).coerceIn(0f, 1f) else 0f
                } else 0f,
                onLocation = onLocation,
                greeting = greeting(now),
                streak = streak,
                prayed = prayed,
            )
        }

        item {
            // İçerik, kahraman alanın üzerine taşan yuvarlak köşeli bir sayfa gibi durur.
            Column(
                Modifier
                    // 28dp yukarı kaydır ve yüksekliği de o kadar azalt: içerik öğenin sınırları içinde kalsın.
                    .layout { m, c ->
                        val p = m.measure(c)
                        val shift = 28.dp.roundToPx()
                        layout(p.width, (p.height - shift).coerceAtLeast(0)) { p.place(0, -shift) }
                    }
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PermissionBanner(onSettings)
                error?.let { msg -> Notice(msg, action = "Tekrar dene", onAction = vm::retry) }
                if (today == null && next == null) {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        if (loading || error == null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(12.dp))
                                Text("Vakitler indiriliyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    today?.let { KerahatBanner(it, now) { onNavigate(Tab.EXPLORE, ExploreSection.KERAHAT) } }
                    ShortcutsRow(onNavigate)
                }
            }
        }
        if (today == null && next == null) return@LazyColumn

        // Her kart ayrı bir liste öğesi: dev tek parça içerik bazı telefonlarda dokunuşları kaçırıyordu.
        fun card(content: @Composable () -> Unit) = item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp)) { content() }
        }

        today?.let { day ->
            if (day.hijri.contains("ramazan", ignoreCase = true)) card { RamadanCard(day, days, now) }
            card {
                val count = Vakit.prayers.count { it in prayed }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionHeader("Bugünün vakitleri", trailing = "$count/5 kılındı")
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 0.dp,
                        shadowElevation = 1.dp,
                    ) {
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Vakit.entries.forEach { v ->
                                VakitRow(
                                    vakit = v,
                                    time = day.timeText(v),
                                    isCurrent = v == current,
                                    isNext = next?.let { it.vakit == v && it.day.date == day.date } == true,
                                    entered = !day.at(v).isAfter(now),
                                    prayed = v in prayed,
                                    onPrayedChange = { vm.togglePrayed(v, it) },
                                )
                            }
                        }
                    }
                    DayProgress(count)
                }
            }
            card { NowCard(day, days.firstOrNull { it.date > day.date }, now) { onNavigate(Tab.EXPLORE, ExploreSection.NAFILE) } }
        }
        card { QiblaAndDayRow(onQibla = { onNavigate(Tab.QIBLA, null) }, onDays = { onNavigate(Tab.GUNLER, null) }) }
        if (simpleHome) {
            card {
                Text("Sade ana ekran açık. Diğer kartları görmek için Ayarlar › Yazı boyutu ve sade ekran.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@LazyColumn
        }
        card { SectionHeader("Günün ayeti, hadisi ve duası", trailing = "Tümü ›", onTrailing = { onNavigate(Tab.EXPLORE, ExploreSection.DAILY) }) }
        card { DailyCard() }
        card { WeekCard(history, streak) { onNavigate(Tab.TRACK, null) } }
        card { SureOfDayCard { onNavigate(Tab.QURAN, null) } }
        card { TesbihatCard { onNavigate(Tab.EXPLORE, ExploreSection.ZIKIR) } }
        card { SectionHeader("Günün camii", trailing = "Tümü ›", onTrailing = { onNavigate(Tab.EXPLORE, ExploreSection.MOSQUE) }) }
        card { MosqueOfDay { onNavigate(Tab.EXPLORE, ExploreSection.MOSQUE) } }
        card { DailyQuestionCard { onNavigate(Tab.EXPLORE, ExploreSection.QUIZ) } }
        card { SectionHeader("Günün ismi", trailing = "99 isim ›", onTrailing = { onNavigate(Tab.EXPLORE, ExploreSection.ESMA) }) }
        card { EsmaHero(EsmaulHusna.forDate(), Modifier.clickable { onNavigate(Tab.EXPLORE, ExploreSection.ESMA) }) }
        homeMoreItems(onNavigate)
    }
}

@Composable
fun SectionHeader(title: String, trailing: String? = null, onTrailing: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.Bottom) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        trailing?.let {
            Text(
                it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = if (onTrailing != null) Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onTrailing).padding(4.dp) else Modifier,
            )
        }
    }
}

@Composable
private fun Hero(
    place: String,
    day: PrayerDay?,
    current: Vakit?,
    nextVakit: Vakit?,
    nextTime: String?,
    remaining: Duration?,
    progress: Float,
    onLocation: () -> Unit,
    greeting: String,
    streak: Int,
    prayed: Set<Vakit> = emptySet(),
) {
    val white = Color.White
    val night = current == Vakit.YATSI || current == null || current == Vakit.IMSAK
    val heroColors = app.namaztakip.ui.theme.LocalHero.current
    Box(Modifier.fillMaxWidth().background(heroColors?.let { h -> Brush.verticalGradient(h.map { Color(it) }) } ?: skyFor(current))) {
        // Yıldızlar, parıltı ve alt kısımda cami silueti
        Canvas(Modifier.matchParentSize()) {
            val glow = Offset(size.width * 0.5f, size.height * 0.36f)
            drawCircle(Brush.radialGradient(listOf(white.copy(alpha = 0.20f), Color.Transparent), glow, size.width * 0.6f), radius = size.width * 0.6f, center = glow)
            if (night) for (i in 0 until 22) {
                val x = (i * 73 % 100) / 100f * size.width
                val y = (i * 37 % 55) / 100f * size.height
                drawCircle(white.copy(alpha = if (i % 4 == 0) 0.7f else 0.35f), radius = if (i % 3 == 0) 2.4f else 1.3f, center = Offset(x, y))
            }
            mosqueSilhouette(white.copy(alpha = 0.07f))
        }
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassChip(onClick = onLocation) {
                    Icon(Icons.Default.LocationOn, null, tint = white, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(place, color = white, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = white.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.weight(1f))
                GlassChip {
                    Text(if (streak > 0) "$streak gün seri" else "Salahly", color = white, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(greeting, color = white.copy(alpha = 0.9f), style = MaterialTheme.typography.titleMedium)
            day?.let {
                val dateText = LocalDate.parse(it.date).format(DateTimeFormatter.ofPattern("d MMMM, EEEE", trLocale))
                Text(
                    if (it.hijri.isNotBlank()) "$dateText · ${it.hijri}" else dateText,
                    color = white.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall, maxLines = 1,
                )
            }
            Spacer(Modifier.height(18.dp))

            // Halka: iki vakit arasında geçen süre
            val p by animateFloatAsState(progress, label = "progress")
            Box(Modifier.size(232.dp), contentAlignment = Alignment.Center) {
                val accA = app.namaztakip.ui.theme.LocalAccentOnDark.current
                val accB = app.namaztakip.ui.theme.LocalAccent.current
                Canvas(Modifier.matchParentSize()) {
                    val stroke = 10.dp.toPx()
                    val inset = stroke / 2 + 2.dp.toPx()
                    val arcSize = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2)
                    val tl = Offset(inset, inset)
                    drawCircle(white.copy(alpha = 0.08f), radius = size.minDimension / 2 - inset - stroke)
                    drawArc(white.copy(alpha = 0.18f), -90f, 360f, false, tl, arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
                    drawArc(
                        Brush.sweepGradient(listOf(accA, accB, accA)),
                        -90f, 360f * p, false, tl, arcSize,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round),
                    )
                    // ilerleme ucundaki parlak nokta
                    val ang = Math.toRadians((-90.0 + 360.0 * p))
                    val r = arcSize.width / 2
                    val c = Offset(size.width / 2 + (r * kotlin.math.cos(ang)).toFloat(), size.height / 2 + (r * kotlin.math.sin(ang)).toFloat())
                    drawCircle(white, radius = stroke * 0.75f, center = c)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    nextVakit?.let {
                        Icon(painterResource(it.icon()), null, tint = white, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        nextVakit?.let { "${it.label} vaktine" } ?: "Vakitler yükleniyor",
                        color = white.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        remaining?.let(::formatDuration) ?: "--:--:--",
                        color = white,
                        style = CountdownStyle.copy(fontSize = 44.sp),
                    )
                    if (nextTime != null) {
                        Text(
                            "Giriş $nextTime", color = app.namaztakip.ui.theme.LocalAccentOnDark.current, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))

            // Cam görünümlü 6 vakit şeridi
            day?.let { d ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(white.copy(alpha = 0.13f))
                        .border(1.dp, white.copy(alpha = 0.18f), RoundedCornerShape(22.dp)).padding(6.dp),
                ) {
                    Vakit.entries.forEach { v ->
                        val isNext = v == nextVakit
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                .background(if (isNext) white.copy(alpha = 0.95f) else Color.Transparent)
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val fg = if (isNext) Color(0xFF14213D) else white
                            Icon(painterResource(v.icon()), null, tint = if (isNext) v.tint() else white.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.height(3.dp))
                            Text(v.label, color = fg.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            Text(d.timeText(v), color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(
                                if (v.isPrayer && v in prayed) "✓" else "·",
                                color = if (isNext) v.tint() else app.namaztakip.ui.theme.LocalAccentOnDark.current,
                                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassChip(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/** Alt kenarda soluk bir cami silueti (kubbe + iki minare). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.mosqueSilhouette(color: Color) {
    val w = size.width
    val h = size.height
    val base = h - 28.dp.toPx()
    val cx = w * 0.5f
    val dome = w * 0.16f
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(0f, h); lineTo(0f, base)
        lineTo(cx - dome * 2.2f, base)
        // yan kubbe
        lineTo(cx - dome * 2.2f, base - dome * 0.5f)
        quadraticTo(cx - dome * 1.6f, base - dome * 1.25f, cx - dome * 1.0f, base - dome * 0.5f)
        // ana kubbe
        lineTo(cx - dome, base - dome * 0.7f)
        cubicTo(cx - dome, base - dome * 2.0f, cx + dome, base - dome * 2.0f, cx + dome, base - dome * 0.7f)
        lineTo(cx + dome, base - dome * 0.5f)
        quadraticTo(cx + dome * 1.6f, base - dome * 1.25f, cx + dome * 2.2f, base - dome * 0.5f)
        lineTo(cx + dome * 2.2f, base)
        lineTo(w, base); lineTo(w, h); close()
    }
    drawPath(path, color)
    val mw = 7.dp.toPx()
    for (mx in listOf(cx - dome * 2.8f, cx + dome * 2.8f)) {
        val top = base - dome * 2.6f
        drawRect(color, Offset(mx - mw / 2, top), androidx.compose.ui.geometry.Size(mw, base - top))
        val cone = androidx.compose.ui.graphics.Path().apply {
            moveTo(mx - mw / 2, top); lineTo(mx, top - mw * 2.2f); lineTo(mx + mw / 2, top); close()
        }
        drawPath(cone, color)
    }
}

@Composable
private fun VakitRow(
    vakit: Vakit,
    time: String,
    isCurrent: Boolean,
    isNext: Boolean,
    entered: Boolean,
    prayed: Boolean,
    onPrayedChange: (Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(if (isCurrent) cs.primaryContainer else Color.Transparent, label = "rowbg")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(vakit.tint().copy(alpha = if (isCurrent) 1f else 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(vakit.icon()), null,
                tint = if (isCurrent) Color.White else vakit.tint(),
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(vakit.label, style = MaterialTheme.typography.titleMedium, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium)
            val sub = when {
                isCurrent -> "Şu anki vakit"
                isNext -> "Sıradaki"
                vakit == Vakit.IMSAK -> "Sabah namazı"
                !vakit.isPrayer -> "Kerahat başlar"
                else -> null
            }
            sub?.let {
                Text(
                    it, style = MaterialTheme.typography.bodySmall,
                    color = if (isCurrent || isNext) cs.primary else cs.onSurfaceVariant,
                )
            }
        }
        Text(
            time,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
        )
        Spacer(Modifier.width(12.dp))
        if (vakit.isPrayer) {
            PrayedButton(prayed = prayed, enabled = entered || prayed, onChange = onPrayedChange)
        } else {
            Spacer(Modifier.size(32.dp))
        }
    }
}

@Composable
private fun PrayedButton(prayed: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (prayed) cs.primary else Color.Transparent, label = "pb")
    Box(
        Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, if (prayed) cs.primary else cs.outline.copy(alpha = if (enabled) 1f else 0.4f), CircleShape)
            .clickable(enabled = enabled) { onChange(!prayed) },
        contentAlignment = Alignment.Center,
    ) {
        if (prayed) Icon(Icons.Default.Check, contentDescription = "Kıldım", tint = cs.onPrimary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun DayProgress(count: Int) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(cs.secondaryContainer).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
            val p by animateFloatAsState(count / 5f, label = "ring")
            val track = cs.onSecondaryContainer.copy(alpha = 0.15f)
            val bar = cs.secondary
            Canvas(Modifier.fillMaxSize()) {
                val st = androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                drawArc(track, 0f, 360f, false, style = st)
                drawArc(bar, -90f, 360f * p, false, style = st)
            }
            Text("$count", fontWeight = FontWeight.Bold, color = cs.onSecondaryContainer)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                when (count) {
                    5 -> "Allah kabul etsin"
                    0 -> "Bugün henüz işaretleme yok"
                    else -> "Güzel gidiyorsun"
                },
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = cs.onSecondaryContainer,
            )
            Text(
                if (count == 5) "Bugünün tüm vakitleri tamam." else "Kıldığın vakitleri yuvarlağa dokunarak işaretle.",
                style = MaterialTheme.typography.bodySmall, color = cs.onSecondaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun RamadanCard(today: PrayerDay, days: List<PrayerDay>, now: ZonedDateTime) {
    val iftar = today.at(Vakit.AKSAM)
    val (label, target) = if (now.isBefore(iftar)) {
        "İftara kalan" to iftar
    } else {
        "Sahura (imsak) kalan" to days.firstOrNull { it.date > today.date }?.at(Vakit.IMSAK)
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF3B2470), Color(0xFFB0567A))))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Ramazan", style = MaterialTheme.typography.labelLarge, color = app.namaztakip.ui.theme.LocalAccentOnDark.current)
            Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Text(
            target?.let { formatDuration(Duration.between(now, it).coerceAtLeast(Duration.ZERO)) } ?: "--:--",
            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
            color = Color.White,
        )
    }
}

@Composable
fun Notice(text: String, action: String?, onClose: (() -> Unit)? = null, onAction: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(cs.errorContainer).padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Warning, null, tint = cs.onErrorContainer, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = cs.onErrorContainer, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        action?.let { TextButton(onClick = onAction) { Text(it, textAlign = TextAlign.End) } }
        onClose?.let {
            IconButton(onClick = it, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Kapat", tint = cs.onErrorContainer, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Bildirim / exact alarm izni eksikse ana ekranda kısa bir uyarı gösterir. */
@Composable
private fun PermissionBanner(onSettings: () -> Unit) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }

    @Suppress("UNUSED_VARIABLE") val t = tick
    val prefs = remember { context.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE) }
    var dismissed by remember { mutableStateOf(prefs.getBoolean("perm_banner_dismissed", false)) }
    if (dismissed) return
    val close = { prefs.edit().putBoolean("perm_banner_dismissed", true).apply(); dismissed = true }
    val notif = Permissions.notificationsGranted(context)
    val exact = Permissions.exactAlarmGranted(context)
    when {
        !notif -> Notice("Vakit bildirimleri için izin gerekiyor. Ayarlar'dan da açabilirsin.", "İzin ver", onClose = close) {
            if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else context.startActivity(Permissions.notificationSettings(context))
        }
        !exact -> Notice("Bildirimlerin tam vaktinde gelmesi için alarm izni ver.", "Aç", onClose = close) {
            context.startActivity(Permissions.exactAlarmSettings(context))
        }
        else -> Unit
    }
}

fun formatDuration(d: Duration): String {
    val total = d.seconds
    return "%02d:%02d:%02d".format(total / 3600, (total % 3600) / 60, total % 60)
}


private fun greeting(now: ZonedDateTime): String = when (now.hour) {
    in 4..10 -> "Hayırlı sabahlar ☀️"
    in 11..16 -> "Hayırlı günler"
    in 17..20 -> "Hayırlı akşamlar 🌇"
    else -> "Hayırlı geceler 🌙"
}.let { if (now.dayOfWeek == java.time.DayOfWeek.FRIDAY) "Hayırlı Cumalar 🕌" else it }

@Composable
private fun MosqueOfDay(onClick: () -> Unit) {
    val m = remember { app.namaztakip.content.Mosques.forDate() }
    Box(
        Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
    ) {
        MosquePhoto(m, Modifier.matchParentSize())
        Box(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                .padding(16.dp),
        ) {
            Column {
                Text(m.name, color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("${m.city}, ${m.country} · ${m.year}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
