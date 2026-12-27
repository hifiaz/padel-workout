package id.padel.shared.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StreakLogicTest {
    @Test fun emptyIsZero() {
        val s = StreakLogic.summarize(emptyList(), "2026-12-27")
        assertEquals(0, s.current); assertEquals(0, s.longest); assertFalse(s.didToday)
        assertEquals(30, s.heat.size); assertTrue(s.heat.none { it.trained })
    }
    @Test fun todayTrainedCounts() {
        val s = StreakLogic.summarize(listOf("2026-12-27"), "2026-12-27")
        assertEquals(1, s.current); assertTrue(s.didToday)
        assertTrue(s.heat.last().trained); assertEquals("2026-12-27", s.heat.last().date)
    }
    @Test fun todayNotYetDoneKeepsStreakFromYesterday() {
        val s = StreakLogic.summarize(listOf("2026-12-25", "2026-12-26"), "2026-12-27")
        assertEquals(2, s.current); assertEquals(2, s.longest); assertFalse(s.didToday)
    }
    @Test fun gapBreaksStreak() {
        val s = StreakLogic.summarize(listOf("2026-12-24", "2026-12-25", "2026-12-27"), "2026-12-27")
        assertEquals(1, s.current); assertEquals(2, s.longest)
    }
    @Test fun deduplicatesSameDay() {
        val s = StreakLogic.summarize(listOf("2026-12-26", "2026-12-26", "2026-12-27"), "2026-12-27")
        assertEquals(2, s.current)
    }
    @Test fun ignoresFutureAndUnsorted() {
        val s = StreakLogic.summarize(listOf("2026-12-30", "2026-12-27", "2026-12-25", "2026-12-26"), "2026-12-27")
        assertEquals(3, s.current); assertEquals(3, s.longest)
        assertEquals(30, s.heat.size)
    }
    @Test fun heatCoversLastNDaysEndingToday() {
        val s = StreakLogic.summarize(listOf("2026-12-27", "2026-12-10"), "2026-12-27", days = 7)
        assertEquals(7, s.heat.size)
        assertEquals("2026-12-21", s.heat.first().date)
        assertEquals("2026-12-27", s.heat.last().date)
        assertTrue(s.heat.last().trained)
        assertTrue(s.heat.none { it.date == "2026-12-20" })
    }
}
