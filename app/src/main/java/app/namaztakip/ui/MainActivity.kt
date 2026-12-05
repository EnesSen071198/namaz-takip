package app.namaztakip.ui

import android.os.Build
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext

enum class Tab(val label: String, val icon: ImageVector) {
    TIMES("Vakitler", Icons.Default.Home),
    TRACK("Takip", Icons.Default.DateRange),
    EXPLORE("Keşfet", Icons.Default.Star),
    QIBLA("Kıble", Icons.Default.Place),
    SETTINGS("Ayarlar", Icons.Default.Settings),
}

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App(vm) } }
    }

    override fun onResume() {
        super.onResume()
        vm.onResume()
    }
}

/** Android 12+ cihazlarda duvar kağıdı renklerine uyan Material You teması, eskilerde yeşil tema. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = Color(0xFF7FD1AE), onPrimary = Color(0xFF003826),
            primaryContainer = Color(0xFF1B5E45), onPrimaryContainer = Color(0xFFB4F1D2),
            tertiary = Color(0xFFE6C77A), tertiaryContainer = Color(0xFF5A4A16),
        )
        else -> lightColorScheme(
            primary = Color(0xFF1B6B4F), onPrimary = Color.White,
            primaryContainer = Color(0xFFB4F1D2), onPrimaryContainer = Color(0xFF002115),
            tertiary = Color(0xFF8A6D1F), tertiaryContainer = Color(0xFFFFE08F),
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun App(vm: MainViewModel) {
    val settings by vm.settings.collectAsState()
    var tab by rememberSaveable { mutableStateOf(Tab.TIMES) }
    var choosingLocation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(settings?.hasLocation) {
        if (settings?.hasLocation == false) choosingLocation = true
    }
    val s = settings ?: return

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

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label, maxLines = 1) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            when (tab) {
                Tab.TIMES -> HomeScreen(vm, s, onLocation = { choosingLocation = true }, onSettings = { tab = Tab.SETTINGS })
                Tab.TRACK -> TrackingScreen(vm)
                Tab.EXPLORE -> ExploreScreen(vm)
                Tab.QIBLA -> QiblaScreen()
                Tab.SETTINGS -> SettingsScreen(vm, s, onLocation = { choosingLocation = true })
            }
        }
    }
}
