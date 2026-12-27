package id.padel.shared.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DailyTipsTest {
    @Test fun allHasThirty() {
        assertEquals(30, DailyTips.all.size)
        assertTrue(DailyTips.all.all { it.en.isNotBlank() && it.id.isNotBlank() })
    }
    @Test fun sameDaySameTip() {
        assertEquals(DailyTips.tipFor("2026-12-27"), DailyTips.tipFor("2026-12-27"))
    }
    @Test fun consecutiveDaysDiffer() {
        assertNotEquals(DailyTips.tipFor("2026-12-27"), DailyTips.tipFor("2026-12-28"))
    }
    @Test fun wrapsAfterThirty() {
        assertEquals(DailyTips.tipFor("2026-12-27"), DailyTips.tipFor("2027-01-26"))
    }
}
