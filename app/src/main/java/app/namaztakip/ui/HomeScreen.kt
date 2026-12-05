package app.namaztakip.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.namaztakip.data.AppSettings
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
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
) {
    val days by vm.days.collectAsState()
    val now by vm.now.collectAsState()
    val prayed by vm.prayedToday.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    val today = days.firstOrNull { it.date == LocalDate.now().toString() }
    val next = Repository.nextEvent(days, now)
    val prev = Repository.previousTime(days, now)
    val current = today?.let { Repository.currentVakit(it, now) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeroCard(
                place = settings.placeLabel,
                day = today ?: next?.day,
                nextLabel = next?.vakit?.label,
                nextTime = next?.let { it.day.timeText(it.vakit) },
                remaining = next?.let { Duration.between(now, it.time).coerceAtLeast(Duration.ZERO) },
                progress = if (next != null && prev != null) {
                    val total = Duration.between(prev, next.time).seconds.toFloat()
                    val done = Duration.between(prev, now).seconds.toFloat()
                    if (total > 0) (done / total).coerceIn(0f, 1f) else 0f
                } else 0f,
                onLocation = onLocation,
            )
        }

        item { PermissionBanner(onSettings) }

        error?.let { msg ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(msg)
                        Spacer(Modifier.size(8.dp))
                        OutlinedButton(onClick = vm::retry) { Text("Tekrar dene") }
                    }
                }
            }
        }

        if (today == null && next == null) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    if (loading || error == null) CircularProgressIndicator()
                }
            }
            return@LazyColumn
        }

        if (today != null && today.hijri.contains("ramazan", ignoreCase = true)) {
            item { RamadanCard(today, days, now) }
        }

        today?.let { day ->
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Vakit.entries.forEachIndexed { i, v ->
                            VakitRow(
                                vakit = v,
                                time = day.timeText(v),
                                isCurrent = v == current,
                                isNext = next?.let { it.vakit == v && it.day.date == day.date } == true,
                                entered = !day.at(v).isAfter(now),
                                prayed = v in prayed,
                                onPrayedChange = { vm.togglePrayed(v, it) },
                            )
                            if (i < Vakit.entries.lastIndex) {
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 20.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                )
                            }
                        }
                    }
                }
            }
            item { DailyCard() }
            item { EsmaHero(app.namaztakip.content.EsmaulHusna.forDate()) }
            item {
                val count = Vakit.prayers.count { it in prayed }
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Bugün", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(
                                "$count / 5",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val p by animateFloatAsState(count / 5f, label = "daily")
                        LinearProgressIndicator(
                            progress = { p },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                        if (count == 5) {
                            Spacer(Modifier.height(8.dp))
                            Text("Allah kabul etsin. Bugünün tüm vakitleri tamam.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    place: String,
    day: PrayerDay?,
    nextLabel: String?,
    nextTime: String?,
    remaining: Duration?,
    progress: Float,
    onLocation: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val gradient = Brush.linearGradient(listOf(cs.primary, cs.tertiary))
    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .clip(RoundedCornerShape(32.dp))
            .background(gradient)
            .padding(20.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onLocation).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(place, color = cs.onPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, modifier = Modifier.weight(1f))
            }
            day?.let {
                val dateText = LocalDate.parse(it.date).format(DateTimeFormatter.ofPattern("d MMMM EEEE", trLocale))
                Text(
                    if (it.hijri.isNotBlank()) "$dateText · ${it.hijri}" else dateText,
                    color = cs.onPrimary.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth().padding(start = 28.dp),
                )
            }
            Spacer(Modifier.height(16.dp))

            val ringColor = cs.onPrimary
            val animated by animateFloatAsState(progress, label = "ring")
            Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = ringColor.copy(alpha = 0.22f), startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke),
                    )
                    drawArc(
                        color = ringColor, startAngle = -90f, sweepAngle = 360f * animated, useCenter = false,
                        topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        nextLabel?.let { "$it vaktine" } ?: "Vakitler yükleniyor",
                        color = cs.onPrimary.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        remaining?.let(::formatDuration) ?: "--:--:--",
                        color = cs.onPrimary,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    nextTime?.let {
                        Text(it, color = cs.onPrimary.copy(alpha = 0.9f), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanCard(today: PrayerDay, days: List<PrayerDay>, now: ZonedDateTime) {
    val iftar = today.at(Vakit.AKSAM)
    val (label, target) = if (now.isBefore(iftar)) {
        "İftara kalan" to iftar
    } else {
        val tomorrow = days.firstOrNull { it.date > today.date }
        "Sahura (imsak) kalan" to tomorrow?.at(Vakit.IMSAK)
    }
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ramazan", style = MaterialTheme.typography.labelLarge)
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                target?.let { formatDuration(Duration.between(now, it).coerceAtLeast(Duration.ZERO)) } ?: "--:--",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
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
    val bg = if (isCurrent) cs.primaryContainer else Color.Transparent
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(10.dp).clip(CircleShape).background(
                when {
                    isCurrent -> cs.primary
                    isNext -> cs.tertiary
                    else -> cs.outlineVariant
                }
            )
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                vakit.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
            )
            when {
                vakit == Vakit.IMSAK -> Text("Sabah namazı", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                isNext -> Text("Sıradaki", style = MaterialTheme.typography.bodySmall, color = cs.tertiary)
            }
        }
        Text(time, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(12.dp))
        if (vakit.isPrayer) {
            FilledIconToggleButton(
                checked = prayed,
                onCheckedChange = onPrayedChange,
                enabled = entered || prayed,
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = cs.surfaceVariant,
                    checkedContainerColor = cs.primary,
                ),
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Kıldım",
                    tint = if (prayed) cs.onPrimary else cs.onSurfaceVariant.copy(alpha = if (entered) 0.7f else 0.3f),
                )
            }
        } else {
            Spacer(Modifier.size(40.dp))
        }
    }
}

/** Bildirim / exact alarm izni eksikse ana ekranda uyarı gösterir. */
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
    val notif = Permissions.notificationsGranted(context)
    val exact = Permissions.exactAlarmGranted(context)
    if (notif && exact) return

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bildirimlerin zamanında gelmesi için izin gerekiyor", fontWeight = FontWeight.SemiBold)
            if (!notif) {
                Button(onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.startActivity(Permissions.notificationSettings(context))
                    }
                }) { Text("Bildirim iznini ver") }
            }
            if (!exact) {
                Button(onClick = { context.startActivity(Permissions.exactAlarmSettings(context)) }) {
                    Text("Tam zamanlı alarma izin ver")
                }
            }
            OutlinedButton(onClick = onSettings) { Text("Tüm ayarlar") }
        }
    }
}

fun formatDuration(d: Duration): String {
    val total = d.seconds
    return "%02d:%02d:%02d".format(total / 3600, (total % 3600) / 60, total % 60)
}
