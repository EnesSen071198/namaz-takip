package app.namaztakip.ui

import app.namaztakip.data.Vakit
import java.time.LocalDate

data class Stats(
    val streak: Int,
    val best: Int,
    val last7: List<Pair<LocalDate, Set<Vakit>>>,
    val monthPercent: Int,
    val monthPrayed: Int,
    val totalPrayed: Int,
)

/** Seri: 5 vaktin tamamının kılındığı ardışık gün sayısı. Bugün henüz tamamlanmadıysa dünden geriye sayılır. */
fun computeStats(history: Map<String, Set<Vakit>>, today: LocalDate = LocalDate.now()): Stats {
    fun complete(d: LocalDate) = history[d.toString()]?.containsAll(Vakit.prayers) == true

    var day = if (complete(today)) today else today.minusDays(1)
    var streak = 0
    while (complete(day)) {
        streak++
        day = day.minusDays(1)
    }

    var best = 0
    var run = 0
    val first = history.keys.minOrNull()?.let(LocalDate::parse) ?: today
    var d = first
    while (!d.isAfter(today)) {
        if (complete(d)) { run++; best = maxOf(best, run) } else run = 0
        d = d.plusDays(1)
    }

    val last7 = (6 downTo 0).map { today.minusDays(it.toLong()) }.map { it to (history[it.toString()] ?: emptySet()) }

    val monthStart = today.withDayOfMonth(1)
    val monthPrayed = history.filterKeys { it >= monthStart.toString() }.values.sumOf { s -> s.count { it.isPrayer } }
    val monthPossible = today.dayOfMonth * 5
    return Stats(
        streak = streak,
        best = maxOf(best, streak),
        last7 = last7,
        monthPercent = if (monthPossible == 0) 0 else monthPrayed * 100 / monthPossible,
        monthPrayed = monthPrayed,
        totalPrayed = history.values.sumOf { s -> s.count { it.isPrayer } },
    )
}
