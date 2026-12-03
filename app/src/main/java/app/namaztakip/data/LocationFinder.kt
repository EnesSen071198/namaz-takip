package app.namaztakip.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * GPS / ağ konumunu alır, Android'in ücretsiz Geocoder'ı ile il-ilçe adına çevirir
 * ve Diyanet listesindeki şehir/ilçe ile eşleştirir. Google Play Services gerekmez.
 */
object LocationFinder {
    private val tr = Locale.forLanguageTag("tr-TR")

    data class Match(val city: City, val district: District?)

    /** "Kadıköy" / "KADIKÖY" / "Kadikoy" -> "KADIKOY" */
    fun norm(s: String): String = s.uppercase(tr).map {
        when (it) {
            'İ', 'Î' -> 'I'
            'Ş' -> 'S'
            'Ğ' -> 'G'
            'Ü', 'Û' -> 'U'
            'Ö' -> 'O'
            'Ç' -> 'C'
            'Â' -> 'A'
            else -> it
        }
    }.filter { it.isLetter() }.joinToString("")

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(context: Context): Location? {
        val lm = context.getSystemService(LocationManager::class.java)
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        // Son 30 dk içindeki bilinen konum yeterli (il/ilçe için hassasiyet önemli değil).
        val recent = (providers + LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .filter { System.currentTimeMillis() - it.time < 30 * 60_000L }
            .maxByOrNull { it.time }
        if (recent != null) return recent
        val provider = providers.firstOrNull() ?: return null
        return withTimeoutOrNull(20_000) {
            suspendCancellableCoroutine { cont ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    lm.getCurrentLocation(provider, null, context.mainExecutor) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, { loc -> if (cont.isActive) cont.resume(loc) }, context.mainLooper)
                }
            }
        }
    }

    suspend fun address(context: Context, loc: Location): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, tr)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(15_000) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(loc.latitude, loc.longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull() }.getOrNull()
            }
        }
    }

    fun matchCity(cities: List<City>, address: Address): City? {
        val target = address.adminArea?.let(::norm) ?: return null
        return cities.firstOrNull { norm(it.name) == target || norm(it.nameEn) == target }
            ?: cities.firstOrNull { target.contains(norm(it.name)) }
    }

    fun matchDistrict(city: City, districts: List<District>, address: Address): District? {
        val candidates = listOfNotNull(address.subAdminArea, address.locality, address.subLocality).map(::norm)
        for (c in candidates) {
            districts.firstOrNull { norm(it.name) == c || norm(it.nameEn) == c }?.let { return it }
        }
        // Merkez ilçe çoğu zaman il ile aynı adı taşır.
        return districts.firstOrNull { norm(it.name) == norm(city.name) }
    }
}
