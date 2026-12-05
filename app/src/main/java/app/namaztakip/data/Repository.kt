package app.namaztakip.data

import android.content.Context
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.builtins.ListSerializer
import java.io.File
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class NextEvent(val vakit: Vakit, val time: ZonedDateTime, val day: PrayerDay)

class Repository(private val context: Context) {
    val db = AppDb.create(context)
    val dao = db.dao()
    val settings = Settings(context)

    private val apiDate = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // ---- Şehir / ilçe listeleri (dosyada önbelleklenir, çevrimdışı da açılır) ----

    // Uygulamaya gömülü liste (CI'da indirilir): ilk açılışta internet beklemeden anında açılır.
    private var bundledDistricts: Map<String, List<District>>? = null

    private fun asset(name: String): String? =
        runCatching { context.assets.open(name).bufferedReader().use { it.readText() } }.getOrNull()

    suspend fun cities(): List<City> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        asset("cities.json")?.let { runCatching { Api.json.decodeFromString(ListSerializer(City.serializer()), it) }.getOrNull() }
    }?.takeIf { it.isNotEmpty() }
        ?: cached("cities.json", ListSerializer(City.serializer())) { Api.cities() }

    suspend fun districts(cityId: String): List<District> {
        val bundled = bundledDistricts ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            asset("districts.json")?.let {
                runCatching {
                    Api.json.decodeFromString(
                        kotlinx.serialization.builtins.MapSerializer(
                            kotlinx.serialization.serializer<String>(),
                            ListSerializer(District.serializer()),
                        ),
                        it,
                    )
                }.getOrNull()
            }
        }?.also { bundledDistricts = it }
        bundled?.get(cityId)?.takeIf { it.isNotEmpty() }?.let { return it }
        return cached("districts_$cityId.json", ListSerializer(District.serializer())) { Api.districts(cityId) }
    }

    private suspend fun <T> cached(
        name: String,
        serializer: kotlinx.serialization.KSerializer<List<T>>,
        fetch: suspend () -> List<T>,
    ): List<T> {
        val file = File(context.filesDir, name)
        if (file.exists()) {
            runCatching { return Api.json.decodeFromString(serializer, file.readText()) }
        }
        val list = fetch()
        file.writeText(Api.json.encodeToString(serializer, list))
        return list
    }

    // ---- Vakitler ----

    suspend fun selectLocation(city: City, district: District): Result<Unit> {
        settings.setLocation(city, district)
        return refresh(force = true)
    }

    /**
     * Önbellekte 10 günden az veri kaldıysa (veya force) servisten ~30 günlük vakit çeker.
     */
    suspend fun refresh(force: Boolean = false): Result<Unit> = runCatching {
        val districtId = settings.current().districtId ?: return@runCatching
        val today = LocalDate.now()
        val last = dao.lastDate(districtId)?.let(LocalDate::parse)
        if (!force && last != null && last.isAfter(today.plusDays(10))) return@runCatching
        val days = Api.times(districtId).map { d ->
            PrayerDay(
                districtId = districtId,
                date = LocalDate.parse(d.date, apiDate).toString(),
                imsak = d.imsak, gunes = d.gunes, ogle = d.ogle,
                ikindi = d.ikindi, aksam = d.aksam, yatsi = d.yatsi,
                hijri = d.hijri,
            )
        }
        dao.upsertDays(days)
        dao.deleteBefore(today.minusDays(7).toString())
    }

    suspend fun upcomingDays(count: Int = 3): List<PrayerDay> {
        val districtId = settings.current().districtId ?: return emptyList()
        return dao.daysFrom(districtId, LocalDate.now().toString(), count)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeUpcomingDays(count: Int = 3): Flow<List<PrayerDay>> =
        settings.flow.flatMapLatest { s ->
            val id = s.districtId ?: return@flatMapLatest flowOf(emptyList())
            dao.observeDaysFrom(id, LocalDate.now().toString(), count)
        }

    // ---- Kıldım işaretleri ----

    suspend fun setPrayed(date: String, vakit: Vakit, prayed: Boolean) {
        if (prayed) dao.insertPrayed(PrayedEntry(date, vakit.name, System.currentTimeMillis()))
        else dao.deletePrayed(date, vakit.name)
    }

    fun observePrayed(date: String) = dao.observePrayed(date)

    fun observePrayedSince(from: String) = dao.observePrayedSince(from)

    suspend fun prayedOn(date: String): Set<Vakit> =
        dao.prayedOn(date).mapNotNull { runCatching { Vakit.valueOf(it.vakit) }.getOrNull() }.toSet()

    // ---- Kaza ----

    fun observeKaza() = dao.observeKaza()

    suspend fun addKaza(type: KazaType, delta: Int) {
        val current = dao.kazaCount(type.name) ?: 0
        dao.upsertKaza(KazaEntity(type.name, (current + delta).coerceAtLeast(0)))
    }

    companion object {
        /** Şu andan sonraki ilk vakit (Güneş dahil). */
        fun nextEvent(days: List<PrayerDay>, now: ZonedDateTime = ZonedDateTime.now()): NextEvent? {
            for (day in days) for (v in Vakit.entries) {
                val t = day.at(v)
                if (t.isAfter(now)) return NextEvent(v, t, day)
            }
            return null
        }

        /** Şu andan önceki son vakit girişi (geri sayım halkası için). */
        fun previousTime(days: List<PrayerDay>, now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? =
            days.flatMap { d -> Vakit.entries.map { d.at(it) } }.lastOrNull { !it.isAfter(now) }

        /** Şu an içinde bulunulan vakit (vurgulamak için). */
        fun currentVakit(day: PrayerDay, now: ZonedDateTime = ZonedDateTime.now()): Vakit? =
            Vakit.entries.lastOrNull { !day.at(it).isAfter(now) }
    }
}
