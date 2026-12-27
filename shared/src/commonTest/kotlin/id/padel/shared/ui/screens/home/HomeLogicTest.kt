package id.padel.shared.ui.screens.home

import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.WorkoutRecord
import id.padel.shared.ui.screens.programs.ProgramsNav
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeLogicTest {
    @Test fun recommendedMatchesLevel() {
        assertEquals("Pemula", HomeLogic.recommendedFor(PlayerLevel.BEGINNER).level)
        assertEquals("Menengah", HomeLogic.recommendedFor(PlayerLevel.INTERMEDIATE).level)
        assertEquals("Lanjut", HomeLogic.recommendedFor(PlayerLevel.ADVANCED).level)
    }

    @Test fun latestWorkoutNullWhenEmpty() {
        assertNull(HomeLogic.latestWorkout(emptyList()))
    }

    @Test fun latestWorkoutTakesFirst() {
        val a = record(1L, "A")
        val b = record(2L, "B")
        assertEquals("A", HomeLogic.latestWorkout(listOf(a, b))?.name)
    }

    @Test fun programsNavOpenThenConsumeOnce() {
        ProgramsNav.open("p1")
        assertEquals("p1", ProgramsNav.consume())
        assertNull(ProgramsNav.consume())
    }

    private fun record(id: Long, name: String) = WorkoutRecord(
        id = id, name = name, date = "2026-12-27", programId = null,
        source = "session", entriesJson = "[]", totalSeconds = 60, createdAt = 0L,
    )
}
