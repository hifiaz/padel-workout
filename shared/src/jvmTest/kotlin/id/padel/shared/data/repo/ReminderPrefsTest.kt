package id.padel.shared.data.repo

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.padel.db.PadelDb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReminderPrefsTest {
    private fun repo(): WorkoutRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PadelDb.Schema.create(driver)
        return WorkoutRepository(PadelDb(driver))
    }

    @Test fun defaultsAreDisabledAnd1630() {
        val s = SettingsRepository(repo())
        assertFalse(s.reminderEnabled.value)
        assertEquals(16 to 30, s.reminderHourMinute.value)
    }

    @Test fun setReminderUpdatesFlowsAndPersistsAcrossRestart() {
        val r = repo()
        val s = SettingsRepository(r)
        s.setReminder(true, 7, 5)
        assertTrue(s.reminderEnabled.value)
        assertEquals(7 to 5, s.reminderHourMinute.value)

        // Simulasi restart: repository baru membaca DB yang sama
        val again = SettingsRepository(r)
        assertTrue(again.reminderEnabled.value)
        assertEquals(7 to 5, again.reminderHourMinute.value)
    }

    @Test fun disableKeepsTime() {
        val s = SettingsRepository(repo())
        s.setReminder(true, 7, 5)
        s.setReminder(false, 7, 5)
        assertFalse(s.reminderEnabled.value)
        assertEquals(7 to 5, s.reminderHourMinute.value)
    }
}
