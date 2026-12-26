package id.padel.shared.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogParserTest {

    private val sampleJson = """
    [
      {
        "id": "bodyweight-squat",
        "name": "Bodyweight Squat",
        "muscles": [
          { "name": "Quads", "share": 1.0 },
          { "name": "Glutes", "share": 0.85 },
          { "name": "Adductors", "share": 0.5 },
          { "name": "Hamstrings", "share": 0.35 }
        ],
        "mistakes": [
          { "id": "knees", "label": "Knees cave in", "region": "knees" },
          { "id": "heels", "label": "Heels come off the floor", "region": "feet" },
          { "id": "back", "label": "Back rounds", "region": "back" }
        ],
        "frames": 120,
        "fps": 30,
        "set": "a_squat"
      }
    ]
    """.trimIndent()

    @Test
    fun parsesExerciseIdAndName() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals(1, exercises.size)
        assertEquals("bodyweight-squat", exercises[0].id)
        assertEquals("Bodyweight Squat", exercises[0].name)
    }

    @Test
    fun parsesMuscles() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals(4, exercises[0].muscles.size)
        assertEquals("Quads", exercises[0].muscles[0].name)
        assertEquals(1.0, exercises[0].muscles[0].share)
    }

    @Test
    fun parsesMistakes() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals(3, exercises[0].mistakes.size)
        assertEquals("Knees cave in", exercises[0].mistakes[0].label)
        assertEquals("knees", exercises[0].mistakes[0].region)
    }

    @Test
    fun parsesFramesAndFps() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals(120, exercises[0].frames)
        assertEquals(30, exercises[0].fps)
        assertEquals("a_squat", exercises[0].set)
    }

    @Test
    fun muscleNamesReturnsOrderedNames() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals(listOf("Quads", "Glutes", "Adductors", "Hamstrings"), exercises[0].muscleNames)
    }

    @Test
    fun dominantMuscleIsHighestShare() {
        val exercises = CatalogParser.parse(sampleJson)
        assertEquals("Quads", exercises[0].dominantMuscle)
    }

    @Test
    fun emptyCatalogParsesToEmptyList() {
        assertTrue(CatalogParser.parse("[]").isEmpty())
    }

    @Test
    fun missingOptionalFieldsDefaultGracefully() {
        val exercises = CatalogParser.parse("""[{"id":"x","name":"X"}]""")
        assertEquals("x", exercises[0].id)
        assertTrue(exercises[0].muscles.isEmpty())
        assertTrue(exercises[0].mistakes.isEmpty())
        assertNull(exercises[0].set)
    }
}
