package app.namaztakip.ui

import app.namaztakip.ui.theme.icon
import app.namaztakip.ui.theme.tint
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import kotlinx.coroutines.launch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.namaztakip.data.AppSettings
import app.namaztakip.data.Settings
import app.namaztakip.data.Vakit

private enum class SetPage(val emoji: String, val title: String, val color: Long) {
    KONUM("📍", "Konum", 0xFF2E9E6E),
    GORUNUM("🎨", "Tema ve renkler", 0xFF7B5CC4),
    YAZI("🔠", "Yazı boyutu ve sade ekran", 0xFF1F6F8B),
    SIMGE("📱", "Uygulama simgesi", 0xFF5B4BA8),
    BILDIRIM("🔔", "Bildirim çubuğu", 0xFFD9573B),
    VAKIT("⏰", "Vakit bildirimleri ve alarm", 0xFFC08A1E),
    SES("🎵", "Bildirim ve alarm sesi", 0xFFC2416B),
    SESSIZ("🤫", "Sessiz mod", 0xFF3F7CC2),
    YEDEK("💾", "Yedekle ve geri yükle", 0xFF2E7D4F),
    HAKKINDA("ℹ️", "Hakkında", 0xFF5C6761),
}

@Composable
fun SettingsScreen(vm: MainViewModel, settings: AppSettings, onLocation: () -> Unit) {
    var page by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }
    page?.let { name ->
        val pg = SetPage.valueOf(name)
        androidx.activity.compose.BackHandler { page = null }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ScreenTitle(pg.title, emoji = pg.emoji, onBack = { page = null }) }
            when (pg) {
                SetPage.KONUM -> item {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Konum", style = MaterialTheme.typography.labelLarge)
                                Text(settings.placeLabel, style = MaterialTheme.typography.titleMedium)
                            }
                            OutlinedButton(onClick = onLocation) { Text("Değiştir") }
                        }
                    }
                }
                SetPage.GORUNUM -> item { AppearanceCard() }
                SetPage.YAZI -> item { FontSizeCard() }
                SetPage.SIMGE -> item { LogoCard() }
                SetPage.BILDIRIM -> {
                    item { PinnedCard(settings.pinned, vm::setPinned) }
                    if (settings.pinned) item { NotifStyleCard() }
                    item { PermissionSection() }
                }
                SetPage.SES -> item { SoundCard() }
                SetPage.SESSIZ -> item {
                    SilentCard(
                        friday = settings.silentFriday,
                        all = settings.silentAll,
                        minutes = settings.silentMinutes,
                        onFriday = { vm.setSilentFriday(it) },
                        onAll = { vm.setSilentAll(it) },
                        onMinutes = { vm.setSilentMinutes(it) },
                    )
                }
                SetPage.VAKIT -> {
                    item { ExtraNotifCard(settings.placeLabel) }
                    items(Vakit.entries) { v ->
                        VakitSettingCard(
                            vakit = v,
                            notifyAt = settings.notifyAt[v] == true,
                            minutesBefore = settings.minutesBefore[v] ?: 0,
                            alarmMinutes = settings.alarmMinutes[v] ?: -1,
                            onNotifyAt = { vm.setNotifyAt(v, it) },
                            onMinutes = { vm.setMinutesBefore(v, it) },
                            onAlarm = { vm.setAlarmMinutes(v, it) },
                        )
                    }
                }
                SetPage.YEDEK -> item { BackupCard() }
                SetPage.HAKKINDA -> item {
                    Card(shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Salahly $version", fontWeight = FontWeight.SemiBold)
                            Text("Vakitler Diyanet İşleri Başkanlığı verisidir; 30 gün önceden indirilir, internet yokken de çalışır.")
                            Text("Reklam yok, hesap yok. Tüm kayıtlarınız yalnızca bu telefonda tutulur.")
                        }
                    }
                }
            }
        }
        return
    }

    // Ana ayarlar sayfası: üstte özet kartı, altında gruplanmış başlıklar.
    val activeVakit = Vakit.entries.count { settings.notifyAt[it] == true || (settings.alarmMinutes[it] ?: -1) >= 0 }
    val subtitles = mapOf(
        SetPage.KONUM to settings.placeLabel,
        SetPage.GORUNUM to "Tema, vurgu rengi, açık / koyu",
        SetPage.YAZI to "Büyük yazı, Kur'an yazısı, sade ana ekran",
        SetPage.SIMGE to AppLogo.current(context).label,
        SetPage.BILDIRIM to if (settings.pinned) "Açık · görünümü özelleştir" else "Kapalı",
        SetPage.VAKIT to "$activeVakit vakitte açık · Cuma ve günün ayeti",
        SetPage.SES to "Ezan ve uyarı sesleri",
        SetPage.SESSIZ to when { settings.silentAll -> "Tüm vakitlerde"; settings.silentFriday -> "Cuma namazında"; else -> "Kapalı" },
        SetPage.YEDEK to "Kayıtlarını dosyaya al, geri yükle",
        SetPage.HAKKINDA to "Sürüm $version",
    )
    val groups = listOf(
        "Genel" to listOf(SetPage.KONUM, SetPage.GORUNUM, SetPage.YAZI, SetPage.SIMGE),
        "Bildirimler" to listOf(SetPage.BILDIRIM, SetPage.VAKIT, SetPage.SES, SetPage.SESSIZ),
        "Diğer" to listOf(SetPage.YEDEK, SetPage.HAKKINDA),
    )
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("Ayarlar", subtitle = "Uygulamayı kendine göre ayarla", emoji = "⚙️") }
        item {
            val accent = app.namaztakip.ui.theme.LocalAccent.current
            val cs = MaterialTheme.colorScheme
            androidx.compose.foundation.layout.Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(cs.primary, androidx.compose.ui.graphics.lerp(accent, androidx.compose.ui.graphics.Color.Black, 0.35f))))
                    .clickable { page = SetPage.KONUM.name }.padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) { Text("📍", fontSize = androidx.compose.ui.unit.TextUnit(26f, androidx.compose.ui.unit.TextUnitType.Sp)) }
                    androidx.compose.foundation.layout.Spacer(Modifier.size(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Konumun", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                        Text(settings.placeLabel, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Vakitler bu konuma göre hesaplanır", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Değiştir", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f))
                            .clickable(onClick = onLocation).padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }
        groups.forEach { (title, pages) ->
            item {
                Text(title.uppercase(java.util.Locale.forLanguageTag("tr-TR")), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp, top = 8.dp))
            }
            item {
                androidx.compose.material3.Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column {
                        pages.forEachIndexed { i, pg ->
                            if (i > 0) androidx.compose.material3.HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Row(
                                Modifier.fillMaxWidth().clickable { page = pg.name }.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(androidx.compose.ui.graphics.Color(pg.color)),
                                    contentAlignment = Alignment.Center,
                                ) { Text(pg.emoji, fontSize = androidx.compose.ui.unit.TextUnit(20f, androidx.compose.ui.unit.TextUnitType.Sp)) }
                                androidx.compose.foundation.layout.Spacer(Modifier.size(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(pg.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(subtitles[pg].orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Salahly $version · Reklamsız, hesapsız", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun VakitSettingCard(
    vakit: Vakit,
    notifyAt: Boolean,
    minutesBefore: Int,
    alarmMinutes: Int,
    onNotifyAt: (Boolean) -> Unit,
    onMinutes: (Int) -> Unit,
    onAlarm: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val summary = buildList {
        if (notifyAt) add("Bildirim açık")
        if (minutesBefore > 0) add("$minutesBefore dk önce hatırlat")
        if (alarmMinutes == 0) add("Alarm vaktinde") else if (alarmMinutes > 0) add("Alarm $alarmMinutes dk önce")
    }.ifEmpty { listOf("Kapalı") }.joinToString(" · ")
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(vakit.tint().copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) { androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(vakit.icon()), null, tint = vakit.tint(), modifier = Modifier.size(22.dp)) }
                androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { expanded = !expanded }.padding(horizontal = 6.dp, vertical = 2.dp)) {
                    Text(vakit.label + if (expanded) "  ▴" else "  ▾", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = notifyAt, onCheckedChange = onNotifyAt)
            }
            if (expanded) {
            Text(
                if (vakit == Vakit.GUNES) "Güneş doğunca bildir" else "Vakit girince bildir (sağdaki düğme)",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                if (vakit == Vakit.GUNES) "Sabah namazının çıkmasına kala hatırlat" else "Vakitten önce hatırlat",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Settings.BEFORE_OPTIONS.forEach { m ->
                    FilterChip(
                        selected = m == minutesBefore,
                        onClick = { onMinutes(m) },
                        label = { Text(if (m == 0) "Kapalı" else "$m dk") },
                    )
                }
            }
            Text(
                if (vakit == Vakit.IMSAK) "⏰ Alarm (sahur / sabah için ideal)" else "⏰ Alarm (kapatana kadar çalar)",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Settings.ALARM_OPTIONS.forEach { m ->
                    FilterChip(
                        selected = m == alarmMinutes,
                        onClick = { onAlarm(m) },
                        label = {
                            Text(
                                when {
                                    m < 0 -> "Kapalı"
                                    m == 0 -> "Vaktinde"
                                    else -> "$m dk önce"
                                }
                            )
                        },
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun PermissionSection() {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    @Suppress("UNUSED_VARIABLE") val t = tick

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Bildirimlerin gecikmemesi için", fontWeight = FontWeight.SemiBold)
            PermissionRow("Bildirim izni", Permissions.notificationsGranted(context)) {
                if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else context.startActivity(Permissions.notificationSettings(context))
            }
            PermissionRow("Tam zamanlı alarm (exact alarm)", Permissions.exactAlarmGranted(context)) {
                context.startActivity(Permissions.exactAlarmSettings(context))
            }
            PermissionRow("Alarm tam ekran açılabilir", Permissions.fullScreenGranted(context)) {
                context.startActivity(Permissions.fullScreenSettings(context))
            }
            PermissionRow("Pil optimizasyonu kapalı", Permissions.batteryUnrestricted(context)) {
                context.startActivity(Permissions.batterySettings())
            }
            Text(
                "Xiaomi, Huawei, Oppo gibi telefonlarda ayrıca uygulama ayarlarından \"Otomatik başlatma\"yı açın " +
                    "ve pil tasarrufunu \"Kısıtlama yok\" yapın.",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = { context.startActivity(Permissions.appDetails(context)) }) {
                Text("Uygulama ayarlarını aç")
            }
        }
    }
}

@Composable
private fun PermissionRow(label: String, granted: Boolean, onFix: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text((if (granted) "✓ " else "✗ ") + label, modifier = Modifier.weight(1f))
        if (!granted) OutlinedButton(onClick = onFix) { Text("Aç") }
    }
}

@Composable
private fun PinnedCard(pinned: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onChange(true) }
    val change: (Boolean) -> Unit = { on ->
        if (on && Build.VERSION.SDK_INT >= 33 && !Permissions.notificationsGranted(context)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else onChange(on)
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bildirim çubuğunda vakitleri göster", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Sıradaki vakte kalan süre ve günün 5 vakti bildirim çubuğunda sabit durur. Genişletince tüm vakitler görünür.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(checked = pinned && Permissions.notificationsGranted(context), onCheckedChange = change)
        }
    }
}

@Composable
private fun SilentCard(
    friday: Boolean,
    all: Boolean,
    minutes: Int,
    onFriday: (Boolean) -> Unit,
    onAll: (Boolean) -> Unit,
    onMinutes: (Int) -> Unit,
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }
    @Suppress("UNUSED_VARIABLE") val t = tick
    val dnd = app.namaztakip.alarm.SilentMode.hasDndAccess(context)

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Otomatik sessiz", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cuma namazında sessize al", modifier = Modifier.weight(1f))
                Switch(checked = friday, onCheckedChange = onFriday)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Her namaz vaktinde sessize al", modifier = Modifier.weight(1f))
                Switch(checked = all, onCheckedChange = onAll)
            }
            Text("Vakit girişinden itibaren süre", style = MaterialTheme.typography.bodySmall)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Settings.SILENT_OPTIONS.forEach { m ->
                    FilterChip(selected = m == minutes, onClick = { onMinutes(m) }, label = { Text("$m dk") })
                }
            }
            if ((friday || all) && !dnd) {
                Text(
                    "Tam sessiz için \"Rahatsız Etmeyin erişimi\" gerekiyor. İzin verilmezse telefon titreşime alınır.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(onClick = { context.startActivity(Permissions.dndAccessSettings()) }) {
                    Text("Erişim ver")
                }
            }
            Text(
                "Süre bitince telefon eski moduna döner. Bu arada modu kendiniz değiştirirseniz dokunulmaz.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** Cuma ve kerahat hatırlatmaları. */
@Composable
private fun ExtraNotifCard(place: String) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var cuma by remember { mutableStateOf(app.namaztakip.alarm.AlarmScheduler.cumaEnabled(context)) }
    var kerahat by remember { mutableStateOf(app.namaztakip.alarm.AlarmScheduler.kerahatEnabled(context)) }
    var daily by remember { mutableStateOf(app.namaztakip.alarm.AlarmScheduler.dailyEnabled(context)) }
    var dua by remember { mutableStateOf(app.namaztakip.alarm.EzanDuasi.enabled(context)) }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            var duaText by remember { mutableStateOf(app.namaztakip.alarm.EzanDuasi.textEnabled(context)) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("🤲 Bildirimde ezan duası", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Vakit girince gelen bildirimin altında ezan duasının okunuşu ve anlamı yazar. Bildirimi aşağı çekince görünür.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = duaText, onCheckedChange = { duaText = it; app.namaztakip.alarm.EzanDuasi.setTextEnabled(context, it) })
            }
            OutlinedButton(onClick = {
                app.namaztakip.alarm.Notifications.testAt(context, place)
                android.widget.Toast.makeText(context, "Örnek bildirim gönderildi. Bildirim çubuğunu aşağı çek.", android.widget.Toast.LENGTH_LONG).show()
            }) { Text("🔔 Bildirimi dene") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("🔊 Ezan duasını sesli oku", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Bildirimden sonra dua Arapça okunur (telefonun ses motoru, makine sesi). Aşağıdan erkek ya da kadın sesini seçebilirsin. Telefon sessizdeyse okunmaz.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dua, onCheckedChange = { dua = it; app.namaztakip.alarm.EzanDuasi.setEnabled(context, it) })
            }
            if (dua) ArabicVoicePicker()
            if (dua) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { app.namaztakip.alarm.EzanDuasi.test(context) }) { Text("▶ Dinle") }
                TextButton(onClick = {
                    runCatching { context.startActivity(android.content.Intent("com.android.settings.TTS_SETTINGS").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }) { Text("Ses ayarları") }
            }
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("🕌 Cuma hatırlatması", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Cuma sabahı Kehf sûresi, salavat ve cuma namazı", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = cuma, onCheckedChange = {
                    cuma = it; app.namaztakip.alarm.AlarmScheduler.setCumaEnabled(context, it)
                    scope.launch { app.namaztakip.alarm.AlarmScheduler.scheduleAll(context) }
                })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("📖 Günün ayeti, hadisi, duası", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Her sabah 08:30'da kısa bir bildirim", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = daily, onCheckedChange = {
                    daily = it; app.namaztakip.alarm.AlarmScheduler.setDailyEnabled(context, it)
                    scope.launch { app.namaztakip.alarm.AlarmScheduler.scheduleAll(context) }
                })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("⛔ Kerahat uyarısı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Namaz kılınmayan vakit başlayınca", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = kerahat, onCheckedChange = {
                    kerahat = it; app.namaztakip.alarm.AlarmScheduler.setKerahatEnabled(context, it)
                    scope.launch { app.namaztakip.alarm.AlarmScheduler.scheduleAll(context) }
                })
            }
        }
    }
}

/** Kılınan vakitler, kaza borcu, Ramazan ve zikir kayıtlarını dosyaya yedekler / dosyadan geri yükler. */
@Composable
private fun BackupCard() {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            status = app.namaztakip.data.Backup.export(context, uri).fold({ "Yedek kaydedildi ($it vakit kaydı)." }, { "Yedek kaydedilemedi: ${it.message}" })
        }
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            status = app.namaztakip.data.Backup.import(context, uri).fold(
                { "Geri yüklendi ($it vakit kaydı). Ayarların tamamen uygulanması için uygulamayı yeniden açın." },
                { "Geri yüklenemedi: ${it.message}" },
            )
        }
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Hesap olmadığı için verilerin yalnızca bu telefonda durur. Telefon değiştirmeden önce yedek al, yeni telefonda geri yükle.",
                style = MaterialTheme.typography.bodyMedium)
            Text("Yedekte: kıldığın vakitler, kaza borcu, Ramazan ve oruç takibi, zikirler, tema ve kısayollar.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.Button(onClick = {
                    saver.launch("salahly-yedek-${java.time.LocalDate.now()}.json")
                }, Modifier.weight(1f)) { Text("Yedekle") }
                androidx.compose.material3.OutlinedButton(onClick = { opener.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }, Modifier.weight(1f)) { Text("Geri yükle") }
            }
            status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        }
    }
}


/** Büyük yazı modu: uygulama yazı ölçeği, Kur'an Arapça yazı boyutu ve sade ana ekran. */
@Composable
private fun FontSizeCard() {
    val context = LocalContext.current
    val fs by app.namaztakip.ui.theme.ThemeStore.fontScale.collectAsState()
    val simple by app.namaztakip.ui.theme.ThemeStore.simpleHome.collectAsState()
    val ui = remember { context.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE) }
    var ar by remember { mutableStateOf(ui.getInt("ar_size", 28)) }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Yazı boyutu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Uygulamadaki bütün yazılar bu ölçüde büyür. Telefonun kendi yazı ayarının üstüne eklenir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf(1f to "Normal", 1.15f to "Büyük", 1.3f to "Daha büyük", 1.45f to "En büyük").chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (v, l) ->
                        FilterChip(selected = kotlin.math.abs(fs - v) < 0.01f, onClick = { app.namaztakip.ui.theme.ThemeStore.setFontScale(context, v) },
                            label = { Text(l, maxLines = 1) }, modifier = Modifier.weight(1f))
                    }
                }
            }
            Text("Örnek: Öğle vaktine 1 saat 12 dakika kaldı.", style = MaterialTheme.typography.bodyLarge)
            androidx.compose.material3.HorizontalDivider()
            Text("Okuma yazısı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Kur'an, dualar ve Kur'an dersleri: Arapça, okunuş ve meal birlikte büyür.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { ar = (ar - 2).coerceAtLeast(20); ui.edit().putInt("ar_size", ar).apply() }) { Text("A−") }
                Text("$ar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 14.dp))
                OutlinedButton(onClick = { ar = (ar + 2).coerceAtMost(48); ui.edit().putInt("ar_size", ar).apply() }) { Text("A+") }
            }
            Text("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ", fontSize = androidx.compose.ui.unit.TextUnit(ar.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp),
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            Text("Bismillâhirrahmânirrahîm", fontSize = androidx.compose.ui.unit.TextUnit(16f * ar / 28f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Text("Rahmân ve Rahîm olan Allah'ın adıyla.", fontSize = androidx.compose.ui.unit.TextUnit(15f * ar / 28f, androidx.compose.ui.unit.TextUnitType.Sp), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            androidx.compose.material3.HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sade ana ekran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Ana ekranda sadece vakitler, kıble ve kısayollar kalır. Yaşlılar için daha kolay.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = simple, onCheckedChange = { app.namaztakip.ui.theme.ThemeStore.setSimpleHome(context, it) })
            }
        }
    }
}
