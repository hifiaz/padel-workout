package id.padel.shared.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus

/** Satu kotak kalender: tanggal ISO dan apakah ada latihan. */
data class StreakDay(val date: String, val trained: Boolean)

/** Ringkasan streak: saat ini, terpanjang, apakah hari ini sudah latihan, kalender N hari. */
data class StreakSummary(
    val current: Int,
    val longest: Int,
    val didToday: Boolean,
    val heat: List<StreakDay>,
)

/**
 * Streak dihitung dari tanggal workout (YYYY-MM-DD).
 * - Hari ini belum latihan tapi kemarin latihan → streak tetap (belum putus sampai hari berakhir).
 * - Satu hari dengan >1 latihan tetap dihitung satu hari.
 * - Tanggal masa depan diabaikan.
 */
object StreakLogic {
    fun summarize(dates: List<String>, todayIso: String, days: Int = 30): StreakSummary {
        val today = runCatching { LocalDate.parse(todayIso) }.getOrNull()
            ?: return StreakSummary(0, 0, false, emptyList())
        val parsed = dates.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .filter { it <= today }
        val unique = parsed.toSet()

        val didToday = today in unique
        var cursor = if (didToday) today else today.minus(1, DateTimeUnit.DAY)
        var current = 0
        while (cursor in unique) {
            current++
            cursor = cursor.minus(1, DateTimeUnit.DAY)
        }

        var longest = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in unique.sorted()) {
            run = if (prev != null && prev.daysUntil(d) == 1) run + 1 else 1
            if (run > longest) longest = run
            prev = d
        }

        val heat = (days - 1 downTo 0).map { back ->
            val d = today.minus(back, DateTimeUnit.DAY)
            StreakDay(date = d.toString(), trained = d in unique)
        }

        return StreakSummary(current = current, longest = longest, didToday = didToday, heat = heat)
    }
}
