package id.padel.shared.ui.builder

import id.padel.shared.domain.WorkoutEntry
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private fun eid(n: Int) =
    WorkoutEntry(exerciseId = "ex-$n", sets = n, repsOrSeconds = "10", restSeconds = 60)

class BuilderDraftTest {

    @BeforeTest
    fun reset() {
        BuilderDraft.clear()
    }

    @Test
    fun moveDownPutsEntryAfterItsNeighbour() {
        BuilderDraft.addOrUpdate(eid(1))
        BuilderDraft.addOrUpdate(eid(2))
        BuilderDraft.addOrUpdate(eid(3))

        BuilderDraft.moveDown("ex-1")

        assertEquals(listOf("ex-2", "ex-1", "ex-3"), BuilderDraft.state.value.entries.map { it.exerciseId })
    }

    @Test
    fun moveUpPutsEntryBeforeItsNeighbour() {
        BuilderDraft.addOrUpdate(eid(1))
        BuilderDraft.addOrUpdate(eid(2))
        BuilderDraft.addOrUpdate(eid(3))

        BuilderDraft.moveUp("ex-3")

        assertEquals(listOf("ex-1", "ex-3", "ex-2"), BuilderDraft.state.value.entries.map { it.exerciseId })
    }

    @Test
    fun moveUpOnFirstEntryIsNoOp() {
        BuilderDraft.addOrUpdate(eid(1))
        BuilderDraft.addOrUpdate(eid(2))

        BuilderDraft.moveUp("ex-1")

        assertEquals(listOf("ex-1", "ex-2"), BuilderDraft.state.value.entries.map { it.exerciseId })
    }

    @Test
    fun moveDownOnLastEntryIsNoOp() {
        BuilderDraft.addOrUpdate(eid(1))
        BuilderDraft.addOrUpdate(eid(2))

        BuilderDraft.moveDown("ex-2")

        assertEquals(listOf("ex-1", "ex-2"), BuilderDraft.state.value.entries.map { it.exerciseId })
    }

    @Test
    fun addOrUpdateAppendsNewEntryToEnd() {
        BuilderDraft.addOrUpdate(eid(1))
        BuilderDraft.addOrUpdate(eid(2))

        assertEquals(listOf("ex-1", "ex-2"), BuilderDraft.state.value.entries.map { it.exerciseId })
    }
}
