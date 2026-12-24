package app.namaztakip.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.namaztakip.alarm.AlarmScheduler
import app.namaztakip.data.AppSettings
import app.namaztakip.data.City
import app.namaztakip.data.District
import app.namaztakip.data.KazaType
import app.namaztakip.data.LocationFinder
import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Vakit
import app.namaztakip.repo
import app.namaztakip.widget.WidgetUpdater
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.repo

    val settings: StateFlow<AppSettings?> = repo.settings.flow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val days: StateFlow<List<PrayerDay>> = repo.observeUpcomingDays(2)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Saniyede bir ilerleyen saat (geri sayım için). */
    val now: StateFlow<ZonedDateTime> = flow {
        while (true) {
            emit(ZonedDateTime.now())
            delay(1000 - System.currentTimeMillis() % 1000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ZonedDateTime.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    val prayedToday: StateFlow<Set<Vakit>> = now
        .map { it.toLocalDate().toString() }
        .distinctUntilChanged()
        .flatMapLatest { date -> repo.observePrayed(date) }
        .map { list -> list.mapNotNull { runCatching { Vakit.valueOf(it.vakit) }.getOrNull() }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    /** Son ~400 günün kıldım kayıtları: tarih -> kılınan vakitler */
    val history: StateFlow<Map<String, Set<Vakit>>> =
        repo.observePrayedSince(LocalDate.now().minusDays(400).toString())
            .map { list ->
                list.groupBy { it.date }.mapValues { e ->
                    e.value.mapNotNull { runCatching { Vakit.valueOf(it.vakit) }.getOrNull() }.toSet()
                }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val kaza: StateFlow<Map<KazaType, Int>> = repo.observeKaza()
        .map { list -> KazaType.entries.associateWith { t -> list.firstOrNull { it.type == t.name }?.count ?: 0 } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, KazaType.entries.associateWith { 0 })

    fun addKaza(type: KazaType, delta: Int) = viewModelScope.launch { repo.addKaza(type, delta) }

    /** "X günlük kaza borcum var": her vakte X ekler. */
    fun addKazaDays(days: Int) = viewModelScope.launch {
        KazaType.entries.forEach { repo.addKaza(it, days) }
    }

    fun setAlarmMinutes(v: Vakit, minutes: Int) = viewModelScope.launch {
        repo.settings.setAlarmMinutes(v, minutes)
        AlarmScheduler.scheduleAll(getApplication())
    }

    fun setPinned(v: Boolean) = viewModelScope.launch {
        repo.settings.setPinned(v)
        AlarmScheduler.scheduleAll(getApplication())
        WidgetUpdater.updateAll(getApplication())
    }

    fun setSilentFriday(v: Boolean) = viewModelScope.launch {
        repo.settings.setSilentFriday(v)
        if (!v && !repo.settings.current().silentAll) app.namaztakip.alarm.SilentMode.restore(getApplication())
        AlarmScheduler.scheduleAll(getApplication())
    }

    fun setSilentAll(v: Boolean) = viewModelScope.launch {
        repo.settings.setSilentAll(v)
        if (!v && !repo.settings.current().silentFriday) app.namaztakip.alarm.SilentMode.restore(getApplication())
        AlarmScheduler.scheduleAll(getApplication())
    }

    fun setSilentMinutes(v: Int) = viewModelScope.launch {
        repo.settings.setSilentMinutes(v)
        AlarmScheduler.scheduleAll(getApplication())
    }

    /** Şehir/ilçe kimliğiyle doğrudan konum seçer (ekran görüntüsü testleri için). */
    fun selectById(cityId: String, districtId: String) = viewModelScope.launch {
        val city = repo.cities().firstOrNull { it.id == cityId } ?: return@launch
        val district = repo.districts(cityId).firstOrNull { it.id == districtId } ?: return@launch
        selectedCity.value = city
        districts.value = repo.districts(cityId)
        pickDistrict(district) {}
    }

    val loading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    // ---- Konum seçimi ----
    val cities = MutableStateFlow<List<City>>(emptyList())
    val districts = MutableStateFlow<List<District>>(emptyList())
    val selectedCity = MutableStateFlow<City?>(null)
    val gpsStatus = MutableStateFlow<String?>(null)
    val exploreSection = MutableStateFlow<ExploreSection?>(null)
    /** Listeden seçilen ama henüz onaylanmamış ilçe ("Devam et" ile kaydedilir). */
    val chosenDistrict = MutableStateFlow<District?>(null)

    fun onResume() {
        viewModelScope.launch {
            if (repo.refresh().isFailure && days.value.isEmpty()) {
                error.value = "Vakitler indirilemedi. İnternet bağlantınızı kontrol edin."
            }
            AlarmScheduler.scheduleAll(getApplication())
            WidgetUpdater.updateAll(getApplication())
        }
    }

    fun loadCities() {
        if (cities.value.isNotEmpty()) return
        viewModelScope.launch {
            loading.value = true
            runCatching { repo.cities() }
                .onSuccess { cities.value = it; error.value = null }
                .onFailure { error.value = "Şehir listesi alınamadı. İnternet bağlantınızı kontrol edin." }
            loading.value = false
        }
    }

    fun pickCity(city: City?) {
        selectedCity.value = city
        districts.value = emptyList()
        chosenDistrict.value = null
        if (city == null) return
        viewModelScope.launch {
            loading.value = true
            runCatching { repo.districts(city.id) }
                .onSuccess { list ->
                    districts.value = list
                    error.value = null
                    // Merkez ilçe (il ile aynı adlı) ya da tek ilçe varsa hazır seçili gelsin.
                    chosenDistrict.value = list.singleOrNull()
                        ?: list.firstOrNull { LocationFinder.norm(it.name) == LocationFinder.norm(city.name) }
                }
                .onFailure { error.value = "İlçe listesi alınamadı." }
            loading.value = false
        }
    }

    fun confirmLocation(onDone: () -> Unit) {
        chosenDistrict.value?.let { pickDistrict(it, onDone) }
    }

    fun pickDistrict(district: District, onDone: () -> Unit) {
        val city = selectedCity.value ?: return
        viewModelScope.launch {
            // Konumu kaydet ve hemen ana sayfaya geç; vakitler arka planda iner.
            repo.settings.setLocation(city, district)
            error.value = null
            onDone()
            loading.value = true
            val r = repo.refresh(force = true)
            loading.value = false
            if (r.isFailure && days.value.isEmpty()) {
                error.value = "Vakitler indirilemedi. İnternet bağlantınızı kontrol edin."
            }
            AlarmScheduler.scheduleAll(getApplication())
            WidgetUpdater.updateAll(getApplication())
        }
    }

    /** Konum izni verildikten sonra çağrılır. */
    fun detectLocation() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            gpsStatus.value = "Konum alınıyor…"
            val loc = LocationFinder.currentLocation(ctx)
            if (loc == null) {
                gpsStatus.value = "Konum alınamadı. Konum servisinin açık olduğundan emin olun."
                return@launch
            }
            gpsStatus.value = "Adres çözümleniyor…"
            val address = LocationFinder.address(ctx, loc)
            if (address == null) {
                gpsStatus.value = "Adres bulunamadı. Şehrinizi listeden seçin."
                return@launch
            }
            val allCities = runCatching { repo.cities() }.getOrNull()
            val city = allCities?.let { LocationFinder.matchCity(it, address) }
            if (city == null) {
                gpsStatus.value = "\"${address.adminArea}\" listede bulunamadı. Listeden seçin."
                return@launch
            }
            cities.value = allCities
            selectedCity.value = city
            val ds = runCatching { repo.districts(city.id) }.getOrDefault(emptyList())
            districts.value = ds
            val district = LocationFinder.matchDistrict(city, ds, address)
            if (district == null) {
                gpsStatus.value = "${city.name} bulundu, ilçenizi seçin."
                return@launch
            }
            gpsStatus.value = "Konumunuz bulundu. Doğruysa Devam et'e dokunun."
            chosenDistrict.value = district
        }
    }

    // ---- Ayarlar / takip ----
    fun togglePrayed(vakit: Vakit, prayed: Boolean) {
        viewModelScope.launch {
            repo.setPrayed(LocalDate.now().toString(), vakit, prayed)
            WidgetUpdater.updateAll(getApplication())
        }
    }

    /** Takvimden geçmiş bir güne kıldım kaydı girme. */
    fun setPrayedOn(date: LocalDate, vakit: Vakit, prayed: Boolean) {
        viewModelScope.launch {
            repo.setPrayed(date.toString(), vakit, prayed)
            if (date == LocalDate.now()) WidgetUpdater.updateAll(getApplication())
        }
    }

    fun setNotifyAt(v: Vakit, enabled: Boolean) = viewModelScope.launch {
        repo.settings.setNotifyAt(v, enabled)
        AlarmScheduler.scheduleAll(getApplication())
    }

    fun setMinutesBefore(v: Vakit, minutes: Int) = viewModelScope.launch {
        repo.settings.setMinutesBefore(v, minutes)
        AlarmScheduler.scheduleAll(getApplication())
    }

    fun retry() {
        error.value = null
        viewModelScope.launch {
            loading.value = true
            val r = repo.refresh(force = true)
            loading.value = false
            if (r.isFailure) error.value = "Vakitler indirilemedi. İnternet bağlantınızı kontrol edin."
            AlarmScheduler.scheduleAll(getApplication())
            WidgetUpdater.updateAll(getApplication())
        }
    }
}
