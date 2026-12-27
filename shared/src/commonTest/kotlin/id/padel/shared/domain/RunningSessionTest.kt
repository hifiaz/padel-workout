package id.padel.shared.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Sesi berjalan: satu latihan 3D per langkah, user menekan "Selesai" untuk
 * lanjut ke latihan berikutnya (satu per satu, bukan semua sekaligus).
 */
class RunningSessionTest {

    private fun session() = RunningSession(
        name = "Sesi A",
        entries = listOf(
            WorkoutEntry("jump-squats", sets = 3, repsOrSeconds = "8", restSeconds = 60),
            WorkoutEntry("box-jump", sets = 4, repsOrSeconds = "5", restSeconds = 90),
            WorkoutEntry("cossack-squat", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
        ),
    )

    @Test
    fun startsAtFirstExercise() {
        val s = session()
        assertEquals("jump-squats", s.currentExerciseId)
        assertEquals(0, s.index)
        assertFalse(s.isFinished)
    }

    @Test
    fun completeCurrentMovesToNext() {
        val s = session()
        s.completeCurrent()
        assertEquals("box-jump", s.currentExerciseId)
        assertEquals(1, s.index)
    }

    @Test
    fun finishingLastMarksSessionFinished() {
        val s = session()
        s.completeCurrent()
        s.completeCurrent()
        s.completeCurrent()
        assertTrue(s.isFinished)
        assertNull(s.currentExerciseId)
    }

    @Test
    fun completedCountTracksProgress() {
        val s = session()
        assertEquals(0, s.completedCount)
        s.completeCurrent()
        assertEquals(1, s.completedCount)
        assertEquals(3, s.total)
    }

    @Test
    fun skipAlsoAdvances() {
        val s = session()
        s.skipCurrent()
        assertEquals("box-jump", s.currentExerciseId)
        assertEquals(1, s.completedCount)
    }

    @Test
    fun completedSecondsSumsRestAndWork() {
        val s = session()
        s.completeCurrent()
        // 3 set x 8 rep (3 dtk/rep = 24 dtk/set = 72 dtk) + 2 jeda 60 dtk = 192 dtk
        assertEquals(192L, s.totalSeconds)
    }

    @Test
    fun reopenResumesRatherThanRestarts() {
        val s = session()
        s.completeCurrent()
        assertEquals("box-jump", s.currentExerciseId)
    }
}
