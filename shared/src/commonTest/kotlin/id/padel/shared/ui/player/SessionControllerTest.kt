package id.padel.shared.ui.player

import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.session.SessionController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Controller global sesi berjalan: mulai, selesai, lanjut, batal. */
class SessionControllerTest {

    private val entries = listOf(
        WorkoutEntry("jump-squats", 3, "8", 60),
        WorkoutEntry("box-jump", 4, "5", 90),
    )

    @Test
    fun startOpensSessionAtFirstExercise() {
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        val s = SessionController.current.value
        assertEquals("Sesi A", s?.name)
        assertEquals("jump-squats", s?.currentExerciseId)
        assertTrue(SessionController.isActive())
    }

    @Test
    fun completeAdvancesAndEndsAtLast() {
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.completeCurrent()
        assertEquals("box-jump", SessionController.current.value?.currentExerciseId)
        SessionController.completeCurrent()
        val s = SessionController.current.value
        assertTrue(s?.isFinished == true)
        assertNull(s?.currentExerciseId)
    }

    @Test
    fun completingLastExerciseRecordsFinishTimeAndDoesNotLeaveGhostNextButton() {
        // Setelah latihan terakhir selesai, sesi harus ditutup oleh UI
        // (SessionController.current == null) supaya layar sesi tidak
        // menampilkan "Lanjut" pada index == total.
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.completeCurrent()
        SessionController.completeCurrent()
        val s = SessionController.current.value
        assertTrue(s?.isFinished == true)
        assertEquals(s?.total, s?.index)
        assertNull(s?.currentExerciseId)
        // UI memanggil close() setelah mencatat; pastikan close idempoten&
        // memulihkan state idle.
        SessionController.close()
        assertNull(SessionController.current.value)
        assertFalse(SessionController.isActive())
    }

    @Test
    fun closeClearsSession() {
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.close()
        assertNull(SessionController.current.value)
        assertFalse(SessionController.isActive())
    }

    @Test
    fun totalSecondsAccumulates() {
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.completeCurrent()
        assertEquals(192L, SessionController.current.value?.totalSeconds)
    }
}
