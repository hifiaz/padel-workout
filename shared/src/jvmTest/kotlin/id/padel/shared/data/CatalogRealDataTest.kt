package id.padel.shared.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Smoke test dengan katalog ASLI dari repo TalktoFit (411 KB, 680 latihan).
 * Mengunci parser terhadap data produksi, bukan hanya sampel buatan.
 */
class CatalogRealDataTest {

    private val realCatalog: String by lazy {
        this::class.java.classLoader
            .getResourceAsStream("catalog.json")!!
            .readBytes().decodeToString()
    }

    @Test
    fun parsesAll680Exercises() {
        val exercises = CatalogParser.parse(realCatalog)
        assertEquals(680, exercises.size)
    }

    @Test
    fun bodyweightSquatMatchesKnownSchema() {
        val squat = CatalogParser.parse(realCatalog).first { it.id == "bodyweight-squat" }
        assertEquals("Bodyweight Squat", squat.name)
        assertEquals(listOf("Quads", "Glutes", "Adductors", "Hamstrings"), squat.muscleNames)
        assertEquals(3, squat.mistakes.size)
        assertEquals("knees", squat.mistakes.first().id)
    }

    @Test
    fun everyExerciseHasIdAndName() {
        val exercises = CatalogParser.parse(realCatalog)
        assertTrue(exercises.all { it.id.isNotBlank() && it.name.isNotBlank() })
    }

    @Test
    fun idsAreUnique() {
        val exercises = CatalogParser.parse(realCatalog)
        assertEquals(exercises.size, exercises.map { it.id }.toSet().size)
    }
}
