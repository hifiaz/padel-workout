package id.padel.shared.ui.screens.home

import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.WorkoutRecord
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeLogicNextSessionTest {
    private val program = padelPrograms().first()

    private fun record(id: Long, name: String, programId: String? = null) = WorkoutRecord(
        id = id, name = name, date = "2026-12-27", programId = programId,
        source = "session", entriesJson = "[]", totalSeconds = 60, createdAt = id,
    )

    @Test fun emptyStartsAtDayOne() {
        val next = HomeLogic.nextSession(program, emptyList())
        assertEquals(1, next.dayNumber)
        assertEquals(0, next.sessionIndex)
        assertEquals(program.id, next.programId)
    }

    @Test fun oneSessionDoneAdvancesToDayTwo() {
        val next = HomeLogic.nextSession(program, listOf(record(1, "x", program.id)))
        assertEquals(2, next.dayNumber)
        assertEquals(1, next.sessionIndex)
    }

    @Test fun wrapsAfterAllSessions() {
        val next = HomeLogic.nextSession(
            program,
            listOf(record(1, "x", program.id), record(2, "y", program.id)),
        )
        assertEquals(3, next.dayNumber)
        assertEquals(0, next.sessionIndex)
    }

    @Test fun otherProgramRecordsAreIgnored() {
        val next = HomeLogic.nextSession(program, listOf(record(1, "x", "some-other-program")))
        assertEquals(1, next.dayNumber)
        assertEquals(0, next.sessionIndex)
    }

    @Test fun fallsBackToSessionNameMatch() {
        val s0 = program.sessions.first()
        val next = HomeLogic.nextSession(
            program,
            listOf(record(1, "${program.nameEn} — ${s0.nameEn}", null)),
        )
        assertEquals(2, next.dayNumber)
        assertEquals(1, next.sessionIndex)
    }

    @Test fun fallsBackToSessionNameMatchIndonesian() {
        val s0 = program.sessions.first()
        val next = HomeLogic.nextSession(
            program,
            listOf(record(1, "${program.nameId} — ${s0.nameId}", null)),
        )
        assertEquals(2, next.dayNumber)
        assertEquals(1, next.sessionIndex)
    }
}
