package app.namaztakip.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class City(
    @SerialName("SehirAdi") val name: String,
    @SerialName("SehirAdiEn") val nameEn: String = "",
    @SerialName("SehirID") val id: String,
)

@Serializable
data class District(
    @SerialName("IlceAdi") val name: String,
    @SerialName("IlceAdiEn") val nameEn: String = "",
    @SerialName("IlceID") val id: String,
)

@Serializable
data class VakitDto(
    @SerialName("MiladiTarihKisa") val date: String, // dd.MM.yyyy
    @SerialName("HicriTarihUzun") val hijri: String = "",
    @SerialName("Imsak") val imsak: String,
    @SerialName("Gunes") val gunes: String,
    @SerialName("Ogle") val ogle: String,
    @SerialName("Ikindi") val ikindi: String,
    @SerialName("Aksam") val aksam: String,
    @SerialName("Yatsi") val yatsi: String,
)

/**
 * Diyanet İşleri Başkanlığı vakitlerini yayınlayan ücretsiz servis.
 * /vakitler/{ilceId} bugünden itibaren ~30 günlük vakti tek seferde döner.
 */
object Api {
    private const val BASE = "https://ezanvakti.emushaf.net"
    const val TURKIYE_ID = "2"

    val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun cities(countryId: String = TURKIYE_ID): List<City> =
        json.decodeFromString(get("$BASE/sehirler/$countryId"))

    suspend fun districts(cityId: String): List<District> =
        json.decodeFromString(get("$BASE/ilceler/$cityId"))

    suspend fun times(districtId: String): List<VakitDto> =
        json.decodeFromString(get("$BASE/vakitler/$districtId"))

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 20_000
        conn.setRequestProperty("Accept", "application/json")
        try {
            val code = conn.responseCode
            if (code !in 200..299) error("Sunucu hatası: HTTP $code")
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
