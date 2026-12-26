package id.padel.shared.ui.player

import id.padel.shared.data.model.Exercise
import id.padel.shared.data.model.Mistake
import id.padel.shared.data.model.MuscleRef
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlayerModelsTest {

    private val exercise = Exercise(
        id = "bodyweight-squat",
        name = "Bodyweight Squat",
        muscles = listOf(MuscleRef("Quads", 1.0), MuscleRef("Glutes", 0.5)),
        mistakes = listOf(Mistake("knees", "Knees cave in", "knees")),
        frames = 120,
        fps = 30,
        set = "a_squat",
    )

    @Test
    fun toPlayerModelCarriesAllFields() {
        val pm = exercise.toPlayerModel()
        assertEquals("bodyweight-squat", pm.id)
        assertEquals("Bodyweight Squat", pm.name)
        assertEquals(120, pm.frames)
        assertEquals(30, pm.fps)
        assertEquals(listOf("Quads", "Glutes"), pm.muscleNames)
        assertEquals(1, pm.mistakes.size)
        assertEquals("Knees cave in", pm.mistakes.first().label)
    }

    @Test
    fun mistakeByIdFindsRegion() {
        val pm = exercise.toPlayerModel()
        assertEquals("knees", pm.mistakeById("knees")?.region)
        assertNull(pm.mistakeById("tidak-ada"))
    }

    @Test
    fun webUrlUsesIdAndSex() {
        assertEquals(
            "https://cihataykas.github.io/talktofit-3d-exercises/#bodyweight-squat/male",
            PlayerModel.webUrl(exercise.toPlayerModel(), PlayerSex.MALE),
        )
        assertEquals(
            "https://cihataykas.github.io/talktofit-3d-exercises/#bodyweight-squat/female",
            PlayerModel.webUrl(exercise.toPlayerModel(), PlayerSex.FEMALE),
        )
    }
}
