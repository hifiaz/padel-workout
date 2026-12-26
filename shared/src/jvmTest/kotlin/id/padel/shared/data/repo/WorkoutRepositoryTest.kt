package id.padel.shared.data.repo

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.padel.db.PadelDb
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun makeRepo(): WorkoutRepository {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    PadelDb.Schema.create(driver)
    return WorkoutRepository(PadelDb(driver))
}

class WorkoutRepositoryTest {

    private fun repo(): WorkoutRepository = makeRepo()

    @Test
    fun emptyRepoReturnsZeroCount() = runTest {
        assertEquals(0, repo().workoutCount().first())
    }

    @Test
    fun addWorkoutThenCountIsOne() = runTest {
        val r = repo()
        r.addWorkout(
            name = "Lower Body: Power & Lateral",
            dateIso = "2026-12-26",
            programId = "lower-body-power-lateral",
            source = "program",
            entriesJson = """[{"exerciseId":"box-jump","sets":4}]""",
            totalSeconds = 2400,
        )
        assertEquals(1, r.workoutCount().first())
    }

    @Test
    fun workoutsFlowReturnsNewestFirst() = runTest {
        val r = repo()
        r.addWorkout("A", "2026-12-25", null, "builder", "[]", 100)
        r.addWorkout("B", "2026-12-26", null, "builder", "[]", 200)
        val all = r.workouts().first()
        assertEquals(2, all.size)
        assertEquals("B", all.first().name)
    }

    @Test
    fun totalVolumeSumsSeconds() = runTest {
        val r = repo()
        r.addWorkout("A", "2026-12-25", null, "program", "[]", 1500)
        r.addWorkout("B", "2026-12-26", null, "program", "[]", 900)
        assertEquals(2400L, r.totalVolumeSeconds().first())
    }

    @Test
    fun deleteWorkoutRemovesRow() = runTest {
        val r = repo()
        val id = r.addWorkout("A", "2026-12-26", null, "builder", "[]", 100)
        r.deleteWorkout(id)
        assertEquals(0, r.workoutCount().first())
    }

    @Test
    fun settingsRoundtrip() = runTest {
        val r = repo()
        r.setSetting("language", "en")
        assertEquals("en", r.getSetting("language"))
        r.setSetting("language", "id")
        assertEquals("id", r.getSetting("language"))
    }

    @Test
    fun missingSettingIsNull() = runTest {
        assertTrue(repo().getSetting("tidak-ada") == null)
    }

    @Test
    fun workoutRecordsCarryAllFields() = runTest {
        val r = repo()
        r.addWorkout("Sesi Pagi", "2026-12-26", "core-rotation-stability", "program", """[{"x":1}]""", 1234)
        val w = r.workouts().first().first()
        assertEquals("Sesi Pagi", w.name)
        assertEquals("2026-12-26", w.date)
        assertEquals("core-rotation-stability", w.programId)
        assertEquals("program", w.source)
        assertEquals("""[{"x":1}]""", w.entriesJson)
        assertEquals(1234L, w.totalSeconds)
    }

    @Test
    fun favoritesStartEmpty() = runTest {
        assertTrue(repo().favoriteIds().first().isEmpty())
    }

    @Test
    fun toggleFavoriteAddsAndRemoves() = runTest {
        val r = repo()
        r.toggleFavorite("box-jump")
        assertEquals(setOf("box-jump"), r.favoriteIds().first())
        r.toggleFavorite("pallof-press")
        assertEquals(setOf("box-jump", "pallof-press"), r.favoriteIds().first())
        r.toggleFavorite("box-jump")
        assertEquals(setOf("pallof-press"), r.favoriteIds().first())
    }

    @Test
    fun isFavoriteFlowPerExercise() = runTest {
        val r = repo()
        r.toggleFavorite("box-jump")
        assertTrue(r.isFavorite("box-jump").first())
        assertEquals(false, r.isFavorite("push-up").first())
    }
}

class WorkoutRepositoryUpdateTest {
    private fun repo(): WorkoutRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PadelDb.Schema.create(driver)
        return WorkoutRepository(PadelDb(driver))
    }

    @Test
    fun updateWorkoutRewritesNameDateEntriesAndDuration() = runTest {
        val r = repo()
        val id = r.addWorkout("Lama", "2026-12-25", null, "builder", "[]", 100)

        r.updateWorkout(
            id = id,
            name = "Baru",
            dateIso = "2026-12-26",
            entriesJson = """[{"exerciseId":"box-jump","sets":4}]""",
            totalSeconds = 300,
        )

        val w = r.workouts().first().single()
        assertEquals("Baru", w.name)
        assertEquals("2026-12-26", w.date)
        assertEquals("""[{"exerciseId":"box-jump","sets":4}]""", w.entriesJson)
        assertEquals(300L, w.totalSeconds)
    }

    @Test
    fun updateWorkoutDoesNotCreateNewRow() = runTest {
        val r = repo()
        val id = r.addWorkout("A", "2026-12-25", null, "builder", "[]", 100)
        r.updateWorkout(id, "B", "2026-12-26", "[]", 200)
        assertEquals(1, r.workoutCount().first())
    }

    @Test
    fun updateMissingIdIsNoOp() = runTest {
        val r = repo()
        r.updateWorkout(999L, "X", "2026-12-26", "[]", 1)
        assertEquals(0, r.workoutCount().first())
    }
}
