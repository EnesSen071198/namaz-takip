package app.namaztakip.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.namaztakip.data.AppSettings
import app.namaztakip.data.Repository
import app.namaztakip.data.Vakit
import java.time.Duration
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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
    val current = today?.let { Repository.currentVakit(it, now) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onLocation),
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(settings.placeLabel, maxLines = 1)
                    }
                },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Ayarlar")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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

            next?.let { n ->
                item {
                    val remaining = Duration.between(now, n.time).coerceAtLeast(Duration.ZERO)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("${n.vakit.label} vaktine kalan", style = MaterialTheme.typography.titleMedium)
                            Text(
                                formatDuration(remaining),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("Vakit: ${n.day.timeText(n.vakit)}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            today?.let { day ->
                item {
                    val dateText = LocalDate.parse(day.date)
                        .format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR")))
                    Column {
                        Text(dateText, style = MaterialTheme.typography.titleSmall)
                        if (day.hijri.isNotBlank()) {
                            Text(day.hijri, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                items(Vakit.entries) { v ->
                    val entered = !day.at(v).isAfter(now)
                    VakitRow(
                        vakit = v,
                        time = day.timeText(v),
                        highlighted = v == current,
                        entered = entered,
                        prayed = v in prayed,
                        onPrayedChange = { vm.togglePrayed(v, it) },
                    )
                }
                item {
                    val count = Vakit.prayers.count { it in prayed }
                    Text(
                        "Bugün: $count / 5 vakit kılındı",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VakitRow(
    vakit: Vakit,
    time: String,
    highlighted: Boolean,
    entered: Boolean,
    prayed: Boolean,
    onPrayedChange: (Boolean) -> Unit,
) {
    val colors = if (highlighted) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    } else CardDefaults.cardColors()
    Card(colors = colors, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(vakit.label, style = MaterialTheme.typography.titleMedium)
                if (vakit == Vakit.IMSAK) {
                    Text("Sabah namazı", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(time, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            if (vakit.isPrayer) {
                Checkbox(checked = prayed, enabled = entered || prayed, onCheckedChange = onPrayedChange)
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }
    }
}

/** Bildirim / exact alarm / pil izni eksikse ana ekranda uyarı gösterir. */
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

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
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
