package app.namaztakip.ui

import android.Manifest
import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.data.LocationFinder
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val KAABA_LAT = 21.422487
private const val KAABA_LNG = 39.826206

/** Konumdan Kâbe'ye gerçek kuzeye göre açı (derece, 0-360). */
fun qiblaBearing(lat: Double, lng: Double): Double {
    val lat1 = Math.toRadians(lat)
    val lat2 = Math.toRadians(KAABA_LAT)
    val dLng = Math.toRadians(KAABA_LNG - lng)
    val y = sin(dLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
    return (Math.toDegrees(atan2(y, x)) + 360) % 360
}

private fun norm180(a: Float): Float {
    var x = a % 360f
    if (x > 180f) x -= 360f
    if (x < -180f) x += 360f
    return x
}

@Composable
fun QiblaScreen(onBack: (() -> Unit)? = null) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(Permissions.locationGranted(context)) }
    var location by remember { mutableStateOf<Location?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    LaunchedEffect(granted, attempt) {
        if (!granted) return@LaunchedEffect
        status = "Konum alınıyor…"
        location = LocationFinder.currentLocation(context)
        status = if (location == null) "Konum alınamadı. Konum servisini açıp tekrar deneyin." else null
    }

    // Pusula: rotation vector sensörü, düşük geçiren filtre ile yumuşatılmış.
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensor == null) {
            hasSensor = false
            onDispose { }
        } else {
            val rot = FloatArray(9)
            val orient = FloatArray(3)
            var sinS = 0f
            var cosS = 1f
            val listener = object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rot, e.values)
                    SensorManager.getOrientation(rot, orient)
                    val a = orient[0]
                    sinS = 0.85f * sinS + 0.15f * sin(a)
                    cosS = 0.85f * cosS + 0.15f * cos(a)
                    azimuth = ((Math.toDegrees(atan2(sinS, cosS).toDouble()) + 360) % 360).toFloat()
                }

                override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.fillMaxWidth()) { ScreenTitle("Kıble", subtitle = "Pusula ile Kâbe yönü", emoji = "🧭", onBack = onBack) }

        if (!granted) {
            Text("Kıble yönünü hesaplamak için konumunuz gerekiyor.", textAlign = TextAlign.Center)
            Button(onClick = { launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }) { Text("Konum izni ver") }
            return@Column
        }
        if (!hasSensor) {
            Text("Bu cihazda pusula sensörü bulunamadı.", textAlign = TextAlign.Center)
        }
        val loc = location
        if (loc == null) {
            status?.let { Text(it, textAlign = TextAlign.Center) }
            if (status == "Konum alınıyor…") CircularProgressIndicator()
            else Button(onClick = { attempt++ }) { Text("Tekrar dene") }
            return@Column
        }

        val declination = remember(loc) {
            GeomagneticField(loc.latitude.toFloat(), loc.longitude.toFloat(), loc.altitude.toFloat(), System.currentTimeMillis()).declination
        }
        val qibla = remember(loc) { qiblaBearing(loc.latitude, loc.longitude).toFloat() }
        val heading = (azimuth + declination + 360f) % 360f
        val diff = norm180(qibla - heading)
        val aligned = abs(diff) < 5f

        val cs = MaterialTheme.colorScheme
        val ringColor = if (aligned) cs.primary else cs.outline
        val arrowColor = if (aligned) cs.primary else cs.tertiary
        val northColor = cs.error
        Box(Modifier.fillMaxWidth(0.85f).aspectRatio(1f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2
                val c = Offset(size.width / 2, size.height / 2)
                drawCircle(ringColor, radius = r - 6.dp.toPx(), center = c, style = Stroke(if (aligned) 10.dp.toPx() else 4.dp.toPx()))
                // Kadran: telefonun baktığı yöne göre döner, kırmızı çizgi kuzeyi gösterir.
                rotate(-heading, c) {
                    for (i in 0 until 72) {
                        val long = i % 18 == 0
                        val len = if (long) 22.dp.toPx() else 10.dp.toPx()
                        rotate(i * 5f, c) {
                            drawLine(
                                if (i == 0) northColor else ringColor,
                                Offset(c.x, c.y - r + 14.dp.toPx()),
                                Offset(c.x, c.y - r + 14.dp.toPx() + len),
                                strokeWidth = if (long) 4.dp.toPx() else 2.dp.toPx(),
                            )
                        }
                    }
                }
                // Kıble oku
                rotate(diff, c) {
                    val path = Path().apply {
                        moveTo(c.x, c.y - r * 0.72f)
                        lineTo(c.x - r * 0.12f, c.y - r * 0.30f)
                        lineTo(c.x, c.y - r * 0.38f)
                        lineTo(c.x + r * 0.12f, c.y - r * 0.30f)
                        close()
                    }
                    drawPath(path, arrowColor)
                    drawLine(arrowColor, c, Offset(c.x, c.y - r * 0.38f), strokeWidth = 6.dp.toPx())
                }
                drawCircle(arrowColor, radius = 10.dp.toPx(), center = c)
            }
            Text("🕋", fontSize = 28.sp, modifier = Modifier.padding(top = 4.dp).align(Alignment.TopCenter))
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (aligned) cs.primaryContainer else cs.surfaceContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (aligned) "Kıbleye dönüksünüz" else if (diff > 0) "Sağa dönün" else "Sola dönün",
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text("Kıble açısı: ${qibla.toInt()}° (kuzeyden saat yönünde)", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Telefonu yere paralel tutun. Okun yukarıyı ve 🕋 işaretini göstermesine dönün. " +
                        "Hatalı gösteriyorsa telefonu havada 8 çizerek pusulayı kalibre edin; metal ve mıknatıslardan uzak durun.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}
