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
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val back: (() -> Unit)? = when {
                    selectedCity != null -> ({ vm.pickCity(null) })
                    canGoBack -> onBack
                    else -> null
                }
                if (back != null) {
                    IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") }
                    Spacer(Modifier.width(4.dp))
                }
                Column {
                    Text(
                        if (selectedCity == null) "Şehrini seç" else "İlçeni seç",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        if (selectedCity == null) "Adım 1 / 2 · Vakitler bulunduğun yere göre hesaplanır"
                        else "Adım 2 / 2 · ${pretty(selectedCity!!.name)}",
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    if (Permissions.locationGranted(context)) vm.detectLocation()
                    else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Konumumu otomatik bul")
            }
            gpsStatus?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = cs.primary, modifier = Modifier.padding(top = 8.dp)) }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
            error?.let {
                Notice(it, "Tekrar dene") {
                    vm.error.value = null
                    if (selectedCity == null) vm.loadCities() else vm.pickCity(selectedCity)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(if (selectedCity == null) "Şehir ara" else "İlçe ara") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = cs.surfaceContainer, focusedContainerColor = cs.surfaceContainer,
                    unfocusedBorderColor = cs.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            val q = LocationFinder.norm(query)
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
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

@Composable
private fun ListRow(text: String, selected: Boolean, chevron: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primaryContainer else cs.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Default.Check, null, tint = cs.primary)
        if (chevron) Text("›", style = MaterialTheme.typography.titleLarge, color = cs.onSurfaceVariant)
    }
}
