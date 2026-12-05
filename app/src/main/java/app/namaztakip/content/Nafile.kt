package app.namaztakip.content

import app.namaztakip.data.PrayerDay
import app.namaztakip.data.Vakit
import java.time.Duration
import java.time.ZonedDateTime

data class NafileTime(
    val name: String,
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val rekat: String,
    val info: String,
)

data class KerahatTime(val name: String, val start: ZonedDateTime, val end: ZonedDateTime)

/**
 * Nafile namaz ve kerahat vakitleri, günün Diyanet vakitlerinden hesaplanır.
 * Diyanet, güneşin doğuşundan sonra ve öğleden önce yaklaşık 45 dakikayı kerahat vakti kabul eder.
 */
object Nafile {
    private const val KERAHAT_MIN = 45L

    fun times(today: PrayerDay, tomorrow: PrayerDay?): List<NafileTime> {
        val gunes = today.at(Vakit.GUNES)
        val ogle = today.at(Vakit.OGLE)
        val aksam = today.at(Vakit.AKSAM)
        val yatsi = today.at(Vakit.YATSI)
        val imsakNext = tomorrow?.at(Vakit.IMSAK) ?: today.at(Vakit.IMSAK).plusDays(1)
        val israkStart = gunes.plusMinutes(KERAHAT_MIN)
        val zevalStart = ogle.minusMinutes(KERAHAT_MIN)
        // Kuşluk vakti: gündüzün (imsak–akşam) dörtte biri geçtikten sonrası en faziletli kabul edilir.
        val day = Duration.between(today.at(Vakit.IMSAK), aksam)
        val duhaBest = today.at(Vakit.IMSAK).plus(day.dividedBy(4)).let { if (it.isBefore(israkStart)) israkStart else it }
        val night = Duration.between(aksam, imsakNext)
        val lastThird = imsakNext.minus(night.dividedBy(3))
        return listOf(
            NafileTime("İşrak namazı", israkStart, israkStart.plusMinutes(40), "2 rekât",
                "Güneş doğup kerahat vakti çıktıktan sonra kılınır."),
            NafileTime("Kuşluk (Duhâ) namazı", duhaBest, zevalStart, "2–12 rekât",
                "Güneş yükseldikten öğleye yakın kerahat vaktine kadar kılınabilir. Gösterilen başlangıç en faziletli zamandır."),
            NafileTime("Evvâbîn namazı", aksam.plusMinutes(10), yatsi, "6 rekât",
                "Akşam namazının farz ve sünnetinden sonra, yatsıya kadar kılınır."),
            NafileTime("Teheccüd namazı", lastThird, imsakNext, "2–8 rekât",
                "Yatsıdan sonra bir miktar uyuyup kalkarak kılınır. En faziletli vakti gecenin son üçte biridir."),
        )
    }

    fun kerahat(today: PrayerDay): List<KerahatTime> {
        val gunes = today.at(Vakit.GUNES)
        val ogle = today.at(Vakit.OGLE)
        val aksam = today.at(Vakit.AKSAM)
        return listOf(
            KerahatTime("Güneş doğarken", gunes, gunes.plusMinutes(KERAHAT_MIN)),
            KerahatTime("Güneş tepedeyken (istiva)", ogle.minusMinutes(KERAHAT_MIN), ogle),
            KerahatTime("Güneş batarken", aksam.minusMinutes(KERAHAT_MIN), aksam),
        )
    }
}
