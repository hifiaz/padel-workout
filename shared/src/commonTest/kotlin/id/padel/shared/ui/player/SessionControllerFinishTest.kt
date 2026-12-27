package id.padel.shared.ui.player

import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.session.SessionController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Regresi: setelah latihan terakhir selesai, layar sesi harus tertutup.
 * UI memanggil finishIfDone() yang mengembalikan sesi selesai utk dicatat
 * lalu mengosongkan current, sehingga tidak ada "Lanjut ▶" nyangkut
 * pada index == total.
 */
class SessionControllerFinishTest {

    private val entries = listOf(
        WorkoutEntry("jump-squats", 3, "8", 60),
        WorkoutEntry("box-jump", 4, "5", 90),
    )

    @Test
    fun finishIfDoneReturnsFinishedSessionAndClosesIt() {
        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.completeCurrent()
        // Belum selesai: tidak mengembalikan apa-apa, sesi tetap aktif.
        assertNull(SessionController.finishIfDone())
        assertTrue(SessionController.isActive())

        SessionController.reset()
        SessionController.start("Sesi A", entries)
        SessionController.completeCurrent()
        SessionController.completeCurrent()
        val finished = SessionController.finishIfDone()
        assertNotNull(finished)
        assertEquals("Sesi A", finished.name)
        assertEquals(2, finished.total)
        assertEquals(2, finished.completedCount)
        // Sesi sudah ditutup: layar sesi hilang, tombol "Lanjut" tak tersisa.
        assertNull(SessionController.current.value)
        assertFalse(SessionController.isActive())
    }

    @Test
    fun finishIfDoneWhenIdleReturnsNull() {
        SessionController.reset()
        assertNull(SessionController.finishIfDone())
        assertFalse(SessionController.isActive())
    }
}
