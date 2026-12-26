package app.namaztakip.ui

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.namaztakip.R

enum class AppLogo(val alias: String, val label: String, val colors: List<Long>, val fg: Int) {
    SAFAK("MainActivity", "Şafak", listOf(0xFF1B1446, 0xFF7B3B7A, 0xFFF29A4A), R.drawable.ic_launcher_foreground),
    ZUMRUT("LogoZumrut", "Zümrüt", listOf(0xFF06281E, 0xFF0F5C45, 0xFF2E9E6E), R.drawable.ic_launcher_foreground),
    GECE("LogoGece", "Gece", listOf(0xFF050A1E, 0xFF13224A, 0xFF2E4A86), R.drawable.ic_launcher_foreground),
    ALTIN("LogoAltin", "Altın", listOf(0xFF3E2A08, 0xFF8A5A1E, 0xFFE3B36B), R.drawable.ic_launcher_foreground),
    TURKUAZ("LogoTurkuaz", "Turkuaz", listOf(0xFF052A33, 0xFF0E6E78, 0xFF4DB3B8), R.drawable.ic_launcher_foreground),
    KABE("LogoKabe", "Kâbe", listOf(0xFF000000, 0xFF1A1A1A, 0xFF3A2E14), R.drawable.ic_logo_fg_kabe),
    AYYILDIZ("LogoAyYildiz", "Ay yıldız", listOf(0xFF0A1230, 0xFF16245A, 0xFF24408A), R.drawable.ic_logo_fg_ayyildiz),
    HILAL("LogoHilal", "Hilal", listOf(0xFF1B1446, 0xFF4B2A7A, 0xFFB0567A), R.drawable.ic_logo_fg_hilal),
    KABEALTIN("LogoKabeAltin", "Kâbe altın", listOf(0xFF5A3A0E, 0xFFA8742A, 0xFFF0CC80), R.drawable.ic_logo_fg_kabe),
    KABEYESIL("LogoKabeYesil", "Kâbe yeşil", listOf(0xFF04241A, 0xFF0F5C45, 0xFF3BAE7E), R.drawable.ic_logo_fg_kabe),
    ;

    companion object {
        private fun component(c: Context, l: AppLogo) = ComponentName(c.packageName, "app.namaztakip.ui.${l.alias}")

        fun current(c: Context): AppLogo = entries.firstOrNull { l ->
            val st = c.packageManager.getComponentEnabledSetting(component(c, l))
            st == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                (st == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && l == SAFAK)
        } ?: SAFAK

        /** Önce yeni simgeyi aç, sonra diğerlerini kapat; böylece uygulama hiçbir an simgesiz kalmaz. */
        fun set(c: Context, logo: AppLogo) {
            val pm = c.packageManager
            pm.setComponentEnabledSetting(component(c, logo), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            entries.filter { it != logo }.forEach {
                pm.setComponentEnabledSetting(component(c, it), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            }
        }
    }
}

@Composable
fun LogoCard() {
    val context = LocalContext.current
    var current by remember { mutableStateOf(AppLogo.current(context)) }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Uygulama simgesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            AppLogo.entries.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { l ->
                        val sel = l == current
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable {
                                if (!sel) { AppLogo.set(context, l); current = l }
                            }.padding(4.dp),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.fillMaxWidth(0.8f).aspectRatio(1f).clip(RoundedCornerShape(22.dp))
                                    .background(Brush.verticalGradient(l.colors.map { Color(it) }))
                                    .border(if (sel) 3.dp else 0.dp, if (sel) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(22.dp)),
                            ) { Image(painterResource(l.fg), null, Modifier.fillMaxSize()) }
                            Spacer(Modifier.height(4.dp))
                            Text(l.label, style = MaterialTheme.typography.labelMedium, maxLines = 1, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Text("Simge değişince ana ekrandaki kısayol birkaç saniye içinde yenilenir. Bazı telefonlarda simgeyi ana ekrana yeniden eklemen gerekebilir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
