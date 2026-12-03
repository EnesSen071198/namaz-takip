package app.namaztakip.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.namaztakip.data.LocationFinder
import app.namaztakip.data.pretty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(vm: MainViewModel, canGoBack: Boolean, onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    val cities by vm.cities.collectAsState()
    val districts by vm.districts.collectAsState()
    val selectedCity by vm.selectedCity.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val gpsStatus by vm.gpsStatus.collectAsState()
    var query by rememberSaveable(selectedCity?.id) { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadCities() }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.detectLocation(onDone)
        else vm.gpsStatus.value = "Konum izni verilmedi. Şehrinizi listeden seçebilirsiniz."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedCity == null) "Şehir seç" else "İlçe seç") },
                navigationIcon = {
                    if (selectedCity != null) {
                        IconButton(onClick = { vm.pickCity(null) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    } else if (canGoBack) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    if (Permissions.locationGranted(context)) vm.detectLocation(onDone)
                    else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Konumumu otomatik bul")
            }
            gpsStatus?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = {
                    vm.error.value = null
                    if (selectedCity == null) vm.loadCities() else vm.pickCity(selectedCity)
                }) { Text("Tekrar dene") }
            }

            selectedCity?.let { city ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Şehir: ${pretty(city.name)}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.pickCity(null) }) { Text("Değiştir") }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(if (selectedCity == null) "Şehir ara" else "İlçe ara") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            val q = LocationFinder.norm(query)
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                if (selectedCity == null) {
                    items(cities.filter { q.isEmpty() || LocationFinder.norm(it.name).contains(q) }, key = { it.id }) { c ->
                        ListRow(pretty(c.name)) { vm.pickCity(c) }
                    }
                } else {
                    items(districts.filter { q.isEmpty() || LocationFinder.norm(it.name).contains(q) }, key = { it.id }) { d ->
                        ListRow(pretty(d.name)) { vm.pickDistrict(d, onDone) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListRow(text: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp))
        HorizontalDivider()
    }
}
