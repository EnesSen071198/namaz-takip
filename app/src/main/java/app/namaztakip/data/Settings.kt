package app.namaztakip.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class AppSettings(
    val cityId: String?,
    val cityName: String?,
    val districtId: String?,
    val districtName: String?,
    /** Vakit girişinde bildirim açık mı */
    val notifyAt: Map<Vakit, Boolean>,
    /** Vakitten kaç dakika önce hatırlatılsın (0 = kapalı) */
    val minutesBefore: Map<Vakit, Int>,
    /** Çalar saat: -1 kapalı, 0 vaktinde, >0 vakitten X dk önce */
    val alarmMinutes: Map<Vakit, Int>,
    /** Bildirim panelinde sıradaki vakti sabit göster */
    val pinned: Boolean,
    /** Cuma günü öğle vaktinde otomatik sessize al */
    val silentFriday: Boolean,
    /** Her namaz vaktinde otomatik sessize al */
    val silentAll: Boolean,
    /** Sessizde kalma süresi (dk) */
    val silentMinutes: Int,
) {
    val hasLocation get() = districtId != null
    val placeLabel: String
        get() = when {
            districtName == null -> "Konum seçilmedi"
            cityName == null || cityName.equals(districtName, ignoreCase = true) -> pretty(districtName)
            else -> "${pretty(districtName)}, ${pretty(cityName)}"
        }
}

/** "BALIKESİR" -> "Balıkesir" */
fun pretty(s: String): String {
    val tr = java.util.Locale.forLanguageTag("tr-TR")
    return s.lowercase(tr).split(" ").joinToString(" ") { w ->
        w.replaceFirstChar { it.titlecase(tr) }
    }
}

class Settings(private val context: Context) {
    private object K {
        val cityId = stringPreferencesKey("city_id")
        val cityName = stringPreferencesKey("city_name")
        val districtId = stringPreferencesKey("district_id")
        val districtName = stringPreferencesKey("district_name")
        fun notify(v: Vakit) = booleanPreferencesKey("notify_${v.name}")
        fun before(v: Vakit) = intPreferencesKey("before_${v.name}")
        fun alarm(v: Vakit) = intPreferencesKey("alarm_${v.name}")
        val pinned = booleanPreferencesKey("pinned")
        val silentFriday = booleanPreferencesKey("silent_friday")
        val silentAll = booleanPreferencesKey("silent_all")
        val silentMinutes = intPreferencesKey("silent_minutes")
    }

    val flow: Flow<AppSettings> = context.dataStore.data.map { it.toSettings() }

    suspend fun current(): AppSettings = flow.first()

    suspend fun setLocation(city: City, district: District) {
        context.dataStore.edit {
            it[K.cityId] = city.id
            it[K.cityName] = city.name
            it[K.districtId] = district.id
            it[K.districtName] = district.name
        }
    }

    suspend fun setNotifyAt(v: Vakit, enabled: Boolean) {
        context.dataStore.edit { it[K.notify(v)] = enabled }
    }

    suspend fun setMinutesBefore(v: Vakit, minutes: Int) {
        context.dataStore.edit { it[K.before(v)] = minutes }
    }

    suspend fun setAlarmMinutes(v: Vakit, minutes: Int) {
        context.dataStore.edit { it[K.alarm(v)] = minutes }
    }

    suspend fun setPinned(v: Boolean) = context.dataStore.edit { it[K.pinned] = v }
    suspend fun setSilentFriday(v: Boolean) = context.dataStore.edit { it[K.silentFriday] = v }
    suspend fun setSilentAll(v: Boolean) = context.dataStore.edit { it[K.silentAll] = v }
    suspend fun setSilentMinutes(v: Int) = context.dataStore.edit { it[K.silentMinutes] = v }

    private fun Preferences.toSettings() = AppSettings(
        cityId = this[K.cityId],
        cityName = this[K.cityName],
        districtId = this[K.districtId],
        districtName = this[K.districtName],
        notifyAt = Vakit.entries.associateWith { this[K.notify(it)] ?: it.isPrayer },
        minutesBefore = Vakit.entries.associateWith { this[K.before(it)] ?: if (it.isPrayer) 15 else 0 },
        alarmMinutes = Vakit.entries.associateWith { this[K.alarm(it)] ?: -1 },
        pinned = this[K.pinned] ?: true,
        silentFriday = this[K.silentFriday] ?: false,
        silentAll = this[K.silentAll] ?: false,
        silentMinutes = this[K.silentMinutes] ?: 45,
    )

    companion object {
        val BEFORE_OPTIONS = listOf(0, 5, 10, 15, 20, 30, 45, 60)
        val ALARM_OPTIONS = listOf(-1, 0, 10, 20, 30, 45, 60, 90)
        val SILENT_OPTIONS = listOf(20, 30, 45, 60, 90)
    }
}
