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

enum class Tab(val label: String, val icon: ImageVector) {
    TIMES("Vakitler", Icons.Default.Home),
    TRACK("Takip", Icons.Default.DateRange),
    QURAN("Kur'an", QuranIcon),
    EXPLORE("Keşfet", Icons.Default.Star),
    QIBLA("Kıble", Icons.Default.Place),
    SETTINGS("Ayarlar", Icons.Default.Settings),
}

class MainActivity : ComponentActivity() {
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
        intent?.getStringExtra("section")?.let { s -> vm.exploreSection.value = ExploreSection.entries.firstOrNull { it.name == s } }
        setContent { AppTheme { App(vm, startTab ?: Tab.TIMES) } }
    }

    override fun onResume() {
        super.onResume()
        checkUpdate()
        vm.onResume()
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

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp,
            ) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label, maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            when (tab) {
                Tab.TIMES -> HomeScreen(
                    vm, s,
                    onLocation = { choosingLocation = true },
                    onSettings = { tab = Tab.SETTINGS },
                    onNavigate = { t, section -> vm.exploreSection.value = section; tab = t },
                )
                Tab.TRACK -> TrackingScreen(vm)
                Tab.QURAN -> QuranScreen()
                Tab.EXPLORE -> ExploreScreen(vm)
                Tab.QIBLA -> QiblaScreen()
                Tab.SETTINGS -> SettingsScreen(vm, s, onLocation = { choosingLocation = true })
            }
        }
    }
}
