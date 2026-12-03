package app.namaztakip.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class Screen { HOME, LOCATION, SETTINGS }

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

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val green = Color(0xFF1B5E45)
    val scheme = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Color(0xFF7FD1AE), secondary = Color(0xFF7FD1AE))
    } else {
        lightColorScheme(primary = green, secondary = green)
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun App(vm: MainViewModel) {
    val settings by vm.settings.collectAsState()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

    // İlk açılışta konum seçilmemişse doğrudan konum ekranı.
    LaunchedEffect(settings?.hasLocation) {
        if (settings?.hasLocation == false) screen = Screen.LOCATION
    }
    val s = settings ?: return

    BackHandler(enabled = screen != Screen.HOME && s.hasLocation) { screen = Screen.HOME }

    when (screen) {
        Screen.HOME -> HomeScreen(
            vm = vm,
            settings = s,
            onLocation = { screen = Screen.LOCATION },
            onSettings = { screen = Screen.SETTINGS },
        )
        Screen.LOCATION -> LocationScreen(
            vm = vm,
            canGoBack = s.hasLocation,
            onBack = { screen = Screen.HOME },
            onDone = { screen = Screen.HOME },
        )
        Screen.SETTINGS -> SettingsScreen(vm = vm, settings = s, onBack = { screen = Screen.HOME })
    }
}
