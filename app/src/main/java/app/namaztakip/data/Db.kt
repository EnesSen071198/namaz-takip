package app.namaztakip.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Bir ilçenin bir günlük vakitleri. date = yyyy-MM-dd, saatler HH:mm. */
@Entity(tableName = "prayer_day", primaryKeys = ["districtId", "date"])
data class PrayerDay(
    val districtId: String,
    val date: String,
    val imsak: String,
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String,
    val hijri: String,
) {
    fun timeText(v: Vakit): String = when (v) {
        Vakit.IMSAK -> imsak
        Vakit.GUNES -> gunes
        Vakit.OGLE -> ogle
        Vakit.IKINDI -> ikindi
        Vakit.AKSAM -> aksam
        Vakit.YATSI -> yatsi
    }

    fun localDate(): LocalDate = LocalDate.parse(date)

    fun at(v: Vakit, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime =
        ZonedDateTime.of(localDate(), LocalTime.parse(timeText(v)), zone)
}

/** "Kıldım" kaydı. Kayıt varsa o vakit kılınmış sayılır. */
@Entity(tableName = "prayed", primaryKeys = ["date", "vakit"])
data class PrayedEntry(
    val date: String,
    val vakit: String,
    val markedAt: Long,
)

/** Kaza borcu: tür başına kalan adet. */
@Entity(tableName = "kaza")
data class KazaEntity(
    @PrimaryKey val type: String,
    val count: Int,
)

enum class KazaType(val label: String) {
    SABAH("Sabah"), OGLE("Öğle"), IKINDI("İkindi"), AKSAM("Akşam"), YATSI("Yatsı"), VITIR("Vitir");

    companion object {
        fun of(v: Vakit): KazaType? = when (v) {
            Vakit.IMSAK -> SABAH
            Vakit.OGLE -> OGLE
            Vakit.IKINDI -> IKINDI
            Vakit.AKSAM -> AKSAM
            Vakit.YATSI -> YATSI
            Vakit.GUNES -> null
        }
    }
}

@Dao
interface PrayerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDays(days: List<PrayerDay>)

    @Query("SELECT * FROM prayer_day WHERE districtId = :districtId AND date >= :from ORDER BY date LIMIT :limit")
    suspend fun daysFrom(districtId: String, from: String, limit: Int): List<PrayerDay>

    @Query("SELECT * FROM prayer_day WHERE districtId = :districtId AND date >= :from ORDER BY date LIMIT :limit")
    fun observeDaysFrom(districtId: String, from: String, limit: Int): Flow<List<PrayerDay>>

    @Query("SELECT MAX(date) FROM prayer_day WHERE districtId = :districtId")
    suspend fun lastDate(districtId: String): String?

    @Query("DELETE FROM prayer_day WHERE date < :before")
    suspend fun deleteBefore(before: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayed(entry: PrayedEntry)

    @Query("DELETE FROM prayed WHERE date = :date AND vakit = :vakit")
    suspend fun deletePrayed(date: String, vakit: String)

    @Query("SELECT * FROM prayed WHERE date = :date")
    fun observePrayed(date: String): Flow<List<PrayedEntry>>

    @Query("SELECT * FROM prayed WHERE date = :date")
    suspend fun prayedOn(date: String): List<PrayedEntry>

    @Query("SELECT * FROM prayed WHERE date >= :from")
    fun observePrayedSince(from: String): Flow<List<PrayedEntry>>

    @Query("SELECT * FROM kaza")
    fun observeKaza(): Flow<List<KazaEntity>>

    @Query("SELECT count FROM kaza WHERE type = :type")
    suspend fun kazaCount(type: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKaza(entity: KazaEntity)

    @Query("SELECT * FROM prayed")
    suspend fun allPrayed(): List<PrayedEntry>

    @Query("SELECT * FROM kaza")
    suspend fun allKaza(): List<KazaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayedAll(entries: List<PrayedEntry>)
}

@Database(entities = [PrayerDay::class, PrayedEntry::class, KazaEntity::class], version = 2, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): PrayerDao

    companion object {
        fun create(context: Context): AppDb =
            Room.databaseBuilder(context, AppDb::class.java, "namaz.db")
                .addMigrations(MIGRATION_1_2)
                .build()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `kaza` (`type` TEXT NOT NULL, `count` INTEGER NOT NULL, PRIMARY KEY(`type`))")
            }
        }
    }
}
