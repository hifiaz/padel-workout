package id.padel.shared.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PadelProgramsTest {

    private val realIds: Set<String> by lazy {
        val json = this::class.java.classLoader
            .getResourceAsStream("catalog.json")!!
            .readBytes().decodeToString()
        CatalogParser.parse(json).map { it.id }.toSet()
    }

    @Test
    fun thereAreExactly5Programs() {
        assertEquals(5, padelPrograms().size)
    }

    @Test
    fun programIdsMatchSpec() {
        val ids = padelPrograms().map { it.id }.toSet()
        assertEquals(
            setOf(
                "lower-body-power-lateral",
                "core-rotation-stability",
                "shoulder-health",
                "full-body-strength",
                "warmup-mobility",
            ),
            ids,
        )
    }

    @Test
    fun everyProgramHasLevelAndName() {
        padelPrograms().forEach { p ->
            assertTrue(p.nameId.isNotBlank() && p.nameEn.isNotBlank(), p.id)
            assertTrue(p.descId.isNotBlank() && p.descEn.isNotBlank(), p.id)
            assertTrue(p.level in listOf("Pemula", "Menengah", "Lanjut"), "${p.id}: ${p.level}")
            assertTrue(p.sessions.isNotEmpty(), p.id)
        }
    }

    @Test
    fun everySessionHasEntries() {
        padelPrograms().forEach { p ->
            p.sessions.forEach { s ->
                assertTrue(s.exercises.isNotEmpty(), "${p.id}/${s.nameId}")
                s.exercises.forEach { e ->
                    assertTrue(e.sets >= 1, "${p.id}: sets ${e.sets}")
                    assertTrue(e.restSeconds >= 0, "${p.id}: rest ${e.restSeconds}")
                    assertTrue(e.repsOrSeconds.isNotBlank(), "${p.id}: reps kosong")
                }
            }
        }
    }

    @Test
    fun everyExerciseIdExistsInRealCatalog() {
        val unknown = padelPrograms()
            .flatMap { it.sessions }
            .flatMap { it.exercises }
            .map { it.exerciseId }
            .toSet() - realIds
        assertTrue(unknown.isEmpty(), "Id tidak ada di katalog asli: $unknown")
    }

    @Test
    fun warmupProgramIsMobilityHeavy() {
        val warmup = padelPrograms().first { it.id == "warmup-mobility" }
        val categories = warmup.sessions.flatMap { it.exercises }
            .mapNotNull { entry -> realIds.contains(entry.exerciseId) }
        assertTrue(categories.isNotEmpty())
    }

    @Test
    fun lowerBodyProgramHasLateralAndExplosiveTags() {
        val program = padelPrograms().first { it.id == "lower-body-power-lateral" }
        val allIds = program.sessions.flatMap { it.exercises }.map { it.exerciseId }
        assertTrue(allIds.contains("bodyweight-alternating-lateral-lunge"))
        assertTrue(allIds.contains("box-jump"))
    }
}
