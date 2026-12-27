package app.namaztakip.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size

/** Alt menü sırası: Vakitler ortada. Kıble menüde yok, Vakitler sayfasından açılır. */
enum class Tab(val label: String, val icon: ImageVector, val color: Long, val inBar: Boolean = true) {
    TRACK("Takip", Icons.Default.DateRange, 0xFF2E9E6E),
    QURAN("Kur'an", QuranIcon, 0xFFC08A1E),
    RAMAZAN("Ramazan", CrescentIcon, 0xFF5B4BA8),
    TIMES("Vakitler", Icons.Default.Home, 0),
    GUNLER("Günler", Icons.Default.Favorite, 0xFFB0487A),
    EXPLORE("Keşfet", Icons.Default.Star, 0xFF7B5CC4),
    SETTINGS("Ayarlar", Icons.Default.Settings, 0xFF3F7CC2),
    QIBLA("Kıble", Icons.Default.Place, 0xFF2E7FA8, inBar = false),
}

class AppActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    // Zorunlu güncelleme: Play'de yeni sürüm varsa tam ekran güncelleme açılır; vazgeçilirse yeniden sorulur.
    private val updates by lazy { com.google.android.play.core.appupdate.AppUpdateManagerFactory.create(this) }
    private val updateLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult()
    ) { r -> if (r.resultCode != RESULT_OK) checkUpdate() }

    private fun checkUpdate() {
        runCatching {
            updates.appUpdateInfo.addOnSuccessListener { info ->
                val avail = info.updateAvailability()
                val immediate = com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
                if ((avail == com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE && info.isUpdateTypeAllowed(immediate)) ||
                    avail == com.google.android.play.core.install.model.UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                ) {
                    runCatching {
                        updates.startUpdateFlowForResult(
                            info, updateLauncher,
                            com.google.android.play.core.appupdate.AppUpdateOptions.newBuilder(immediate).build()
                        )
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intent?.let { i ->
            val city = i.getStringExtra("demo_city")
            val district = i.getStringExtra("demo_district")
            if (city != null && district != null) vm.selectById(city, district)
        }
        val startTab = intent?.getStringExtra("tab")?.let { t -> Tab.entries.firstOrNull { it.name == t } }
        intent?.getStringExtra("dua")?.let { PendingOpen.title = it }
        intent?.getStringExtra("section")?.let { s -> vm.exploreSection.value = ExploreSection.entries.firstOrNull { it.name == s } }
        setContent { AppTheme { App(vm, startTab ?: Tab.TIMES) } }
    }

    override fun onResume() {
        super.onResume()
        checkUpdate()
        vm.onResume()
        maybeAskReview()
    }

    /** Birkaç gün kullanan kişiye bir kez Play'in kendi puanlama penceresini gösterir. */
    private fun maybeAskReview() {
        val p = getSharedPreferences("ui", MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val first = p.getLong("first_open", 0L).takeIf { it > 0 } ?: now.also { p.edit().putLong("first_open", it).apply() }
        val opens = p.getInt("open_count", 0) + 1
        p.edit().putInt("open_count", opens).apply()
        if (p.getBoolean("review_asked", false)) return
        if (now - first < 4 * 24 * 3600_000L || opens < 8) return
        p.edit().putBoolean("review_asked", true).apply()
        runCatching {
            val rm = com.google.android.play.core.review.ReviewManagerFactory.create(this)
            rm.requestReviewFlow().addOnCompleteListener { t ->
                if (t.isSuccessful && !isFinishing) rm.launchReviewFlow(this, t.result)
            }
        }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) = app.namaztakip.ui.theme.SalahlyTheme(content)

@Composable
fun App(vm: MainViewModel, startTab: Tab = Tab.TIMES) {
    val settings by vm.settings.collectAsState()
    var tab by rememberSaveable { mutableStateOf(startTab) }
    var choosingLocation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(settings?.hasLocation) {
        if (settings?.hasLocation == false) choosingLocation = true
    }
    val s = settings ?: return

    // Renkli başlıklı ekranlarda (konum, ana sayfa) durum çubuğu simgeleri beyaz olsun.
    val view = androidx.compose.ui.platform.LocalView.current
    val dark = app.namaztakip.ui.theme.isAppDark()
    androidx.compose.runtime.SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val lightIcons = choosingLocation || tab == Tab.TIMES || dark
        androidx.core.view.WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
    }

    if (choosingLocation) {
        BackHandler(enabled = s.hasLocation) { choosingLocation = false }
        LocationScreen(
            vm = vm,
            canGoBack = s.hasLocation,
            onBack = { choosingLocation = false },
            onDone = { choosingLocation = false; tab = Tab.TIMES },
        )
        return
    }

    BackHandler(enabled = tab != Tab.TIMES) { tab = Tab.TIMES }

    // Konum seçildikten sonra bildirim iznini bir kez iste: sabit vakit bildirimi izin olmadan görünmez.
    val context = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.onResume() }
    LaunchedEffect(s.hasLocation) {
        if (!s.hasLocation || Build.VERSION.SDK_INT < 33) return@LaunchedEffect
        val prefs = context.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE)
        if (!Permissions.notificationsGranted(context) && !prefs.getBoolean("asked_notif", false)) {
            prefs.edit().putBoolean("asked_notif", true).apply()
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Açık sekmeye tekrar basınca o sekmenin ana sayfasına dön (içerideki ekranlar kapanır).
    var tabReset by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            BottomBar(if (tab == Tab.QIBLA) Tab.EXPLORE else tab) {
                // Keşfet'e basınca her zaman ana listeye dön (açık bölüm kapanır).
                if (it == Tab.EXPLORE) vm.exploreSection.value = null
                if (it == tab) tabReset++
                tab = it
            }
        },
    ) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            androidx.compose.runtime.key(tab, tabReset) { when (tab) {
                Tab.TIMES -> HomeScreen(
                    vm, s,
                    onLocation = { choosingLocation = true },
                    onSettings = { tab = Tab.SETTINGS },
                    onNavigate = { t, section -> vm.exploreSection.value = section; tab = t },
                )
                Tab.TRACK -> TrackingScreen(vm)
                Tab.QURAN -> QuranScreen()
                Tab.EXPLORE -> ExploreScreen(vm, onQibla = { tab = Tab.QIBLA })
                Tab.QIBLA -> QiblaScreen(onBack = { tab = Tab.EXPLORE })
                Tab.RAMAZAN -> RamazanScreen(vm) { t, section -> vm.exploreSection.value = section; tab = t }
                Tab.GUNLER -> GunlerScreen(asTab = true)
                Tab.SETTINGS -> SettingsScreen(vm, s, onLocation = { choosingLocation = true })
            } }
        }
    }
}

/** Renkli alt menü: her sekmenin kendi rengi var, Vakitler ortada yükseltilmiş daire. */
@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    // Alt menü yazıları büyük yazı modunda büyümesin: 7 sekme sığmıyor.
    val fs by app.namaztakip.ui.theme.ThemeStore.fontScale.collectAsState()
    val d = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, (d.fontScale / fs).coerceAtMost(1.15f)),
    ) { BottomBarContent(selected, onSelect) }
}

@Composable
private fun BottomBarContent(selected: Tab, onSelect: (Tab) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val dark = app.namaztakip.ui.theme.isAppDark()
    val accent = app.namaztakip.ui.theme.LocalAccent.current
    androidx.compose.material3.Surface(
        color = cs.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 16.dp,
    ) {
        androidx.compose.foundation.layout.Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 2.dp).height(80.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Tab.entries.filter { it.inBar }.forEach { t ->
                val isSel = t == selected
                androidx.compose.foundation.layout.Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                        .clickable { onSelect(t) }.padding(vertical = 6.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                ) {
                    if (t == Tab.TIMES) {
                        Box(
                            Modifier.size(if (isSel) 46.dp else 42.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                .background(androidx.compose.ui.graphics.Brush.linearGradient(if (dark) listOf(androidx.compose.ui.graphics.lerp(cs.primary, Color.Black, 0.45f), androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.35f)) else listOf(cs.primary, accent))),
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) { Icon(t.icon, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                    } else {
                        val c = Color(t.color).let { if (dark) androidx.compose.ui.graphics.lerp(it, Color.White, 0.35f) else it }
                        Box(
                            Modifier.clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) androidx.compose.ui.graphics.SolidColor(c.copy(alpha = 0.18f)) else androidx.compose.ui.graphics.SolidColor(Color.Transparent))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) { Icon(t.icon, null, tint = if (isSel) c else c.copy(alpha = 0.55f), modifier = Modifier.size(24.dp)) }
                    }
                    Text(
                        t.label, maxLines = 1, softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, letterSpacing = 0.sp),
                        fontWeight = if (isSel) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                        color = if (isSel) (if (t == Tab.TIMES) cs.primary else Color(t.color).let { if (dark) androidx.compose.ui.graphics.lerp(it, Color.White, 0.35f) else it }) else cs.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
