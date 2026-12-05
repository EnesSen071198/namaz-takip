package app.namaztakip.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.namaztakip.data.LocationFinder
import app.namaztakip.data.pretty

@Composable
fun LocationScreen(vm: MainViewModel, canGoBack: Boolean, onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    val cities by vm.cities.collectAsState()
    val districts by vm.districts.collectAsState()
    val selectedCity by vm.selectedCity.collectAsState()
    val chosen by vm.chosenDistrict.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val gpsStatus by vm.gpsStatus.collectAsState()
    var query by rememberSaveable(selectedCity?.id) { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(Unit) { vm.loadCities() }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.detectLocation()
        else vm.gpsStatus.value = "Konum izni verilmedi. Şehrinizi listeden seçebilirsiniz."
    }

    Box(Modifier.fillMaxSize().background(cs.background)) {
        Column(Modifier.fillMaxSize()) {
            // Renkli başlık: logodaki şafak renkleri
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF5B2E78), Color(0xFFB9586A))))
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val back: (() -> Unit)? = when {
                        selectedCity != null -> ({ vm.pickCity(null) })
                        canGoBack -> onBack
                        else -> null
                    }
                    if (back != null) {
                        IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White) }
                    } else {
                        Text("🕌", fontSize = 26.sp, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    // Adım göstergesi
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(2) { i ->
                            val active = i == 0 || selectedCity != null
                            Box(
                                Modifier.height(6.dp).width(if (active) 28.dp else 14.dp).clip(RoundedCornerShape(3.dp))
                                    .background(if (active) Color(0xFFFFD58A) else Color.White.copy(alpha = 0.3f))
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (selectedCity == null) "Hoş geldin 👋" else pretty(selectedCity!!.name),
                    color = Color(0xFFFFD58A), style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (selectedCity == null) "Şehrini seç" else "İlçeni seç",
                    color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
                )
                Text(
                    "Namaz vakitleri bulunduğun yere göre hesaplanır.",
                    color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.16f))
                        .clickable {
                            if (Permissions.locationGranted(context)) vm.detectLocation()
                            else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFFFFD58A))
                    Spacer(Modifier.width(10.dp))
                    Text("Konumumu otomatik bul", color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                gpsStatus?.let { Text(it, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)) }
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text(if (selectedCity == null) "Şehir ara" else "İlçe ara") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White, focusedContainerColor = Color.White,
                        unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color(0xFF17201C), unfocusedTextColor = Color(0xFF17201C),
                        unfocusedPlaceholderColor = Color(0xFF6B6F80), focusedPlaceholderColor = Color(0xFF6B6F80),
                        unfocusedLeadingIconColor = Color(0xFF5B2E78), focusedLeadingIconColor = Color(0xFF5B2E78),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
            error?.let {
                Box(Modifier.padding(16.dp)) {
                    Notice(it, "Tekrar dene") {
                        vm.error.value = null
                        if (selectedCity == null) vm.loadCities() else vm.pickCity(selectedCity)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            val q = LocationFinder.norm(query)
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedCity == null) {
                    items(cities.filter { q.isEmpty() || LocationFinder.norm(it.name).contains(q) }, key = { it.id }) { c ->
                        ListRow(pretty(c.name), selected = false, chevron = true) { vm.pickCity(c) }
                    }
                } else {
                    // Seçili (merkez) ilçe listenin başında görünsün.
                    val list = districts.filter { q.isEmpty() || LocationFinder.norm(it.name).contains(q) }
                        .sortedByDescending { it.id == chosen?.id }
                    items(list, key = { it.id }) { d ->
                        ListRow(pretty(d.name), selected = chosen?.id == d.id, chevron = false) { vm.chosenDistrict.value = d }
                    }
                }
            }
        }

        // Alt sabit "Devam et" çubuğu
        AnimatedVisibility(
            visible = selectedCity != null && chosen != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).imePadding(),
        ) {
            Surface(shadowElevation = 12.dp, color = cs.surfaceContainer, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    Text(
                        listOfNotNull(chosen?.name, selectedCity?.name).distinct().joinToString(", ") { pretty(it) },
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    )
                    Text("Seçimini onayla, vakitler hazırlansın", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { vm.confirmLocation(onDone) },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(if (loading) "Vakitler hazırlanıyor…" else "Devam et", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}

private val avatarColors = listOf(0xFF5B5FC7, 0xFFE08A2C, 0xFF2F8FC0, 0xFFC2546A, 0xFF0F8A64, 0xFF8A4FBF)

@Composable
private fun ListRow(text: String, selected: Boolean, chevron: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val accent = Color(avatarColors[Math.floorMod(text.hashCode(), avatarColors.size)])
    Row(
        Modifier.fillMaxWidth()
            .shadow(if (selected) 6.dp else 1.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) cs.primary else cs.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) Color.White.copy(alpha = 0.2f) else accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text.take(1), color = if (selected) Color.White else accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
            color = if (selected) cs.onPrimary else cs.onSurface, modifier = Modifier.weight(1f),
        )
        if (selected) Icon(Icons.Default.Check, null, tint = cs.onPrimary)
        if (chevron) Text("›", style = MaterialTheme.typography.headlineSmall, color = accent)
    }
}
