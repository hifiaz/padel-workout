package id.padel.shared.data

import id.padel.shared.data.model.Exercise
import id.padel.shared.data.model.Mistake
import id.padel.shared.data.model.MuscleRef
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PadelMapperTest {

    private fun ex(id: String, name: String = id, muscles: List<String> = emptyList()) =
        Exercise(
            id = id,
            name = name.replace("-", " ").replaceFirstChar { it.uppercase() },
            muscles = muscles.map { MuscleRef(it) },
        )

    @Test
    fun lateralLungeMapsToLateralCategory() {
        val e = ex("bodyweight-alternating-lateral-lunge", muscles = listOf("Glutes", "Adductors"))
        assertEquals("Lateral", PadelMapper.categoryOf(e))
        assertTrue(PadelMapper.tagsOf(e).contains(PadelTag.LATERAL))
    }

    @Test
    fun pallofPressMapsToCoreRotational() {
        val e = ex("cable-pallof-press", muscles = listOf("Core", "Obliques"))
        assertEquals("Core", PadelMapper.categoryOf(e))
        assertTrue(PadelMapper.tagsOf(e).contains(PadelTag.ROTATIONAL))
    }

    @Test
    fun boxJumpMapsToPowerExplosive() {
        val e = ex("box-jump", muscles = listOf("Quads", "Glutes", "Calves"))
        assertEquals("Power", PadelMapper.categoryOf(e))
        assertTrue(PadelMapper.tagsOf(e).contains(PadelTag.EXPLOSIVE))
    }

    @Test
    fun copenhagenPlankGetsInjuryPrevention() {
        val e = ex("copenhagen-plank", muscles = listOf("Adductors", "Core"))
        assertTrue(PadelMapper.tagsOf(e).contains(PadelTag.INJURY_PREVENTION))
    }

    @Test
    fun worldsGreatestStretchMapsToMobility() {
        val e = ex("worlds-greatest-stretch")
        assertEquals("Mobility", PadelMapper.categoryOf(e))
    }

    @Test
    fun singleLegRdlGetsSingleLegTag() {
        val e = ex("single-leg-dumbbell-romanian-deadlift")
        assertTrue(PadelMapper.tagsOf(e).contains(PadelTag.SINGLE_LEG))
    }

    @Test
    fun equipmentFromBodyweightKeyword() {
        val e = ex("bodyweight-squat")
        assertEquals("bodyweight", PadelMapper.equipmentOf(e))
    }

    @Test
    fun equipmentFromDumbbellKeyword() {
        val e = ex("dumbbell-lateral-lunge")
        assertEquals("dumbbell", PadelMapper.equipmentOf(e))
    }

    @Test
    fun bandExerciseMapsToShoulderCategoryWhenDelts() {
        val e = ex("band-external-rotation", muscles = listOf("Rear Delts"))
        assertEquals("Shoulder", PadelMapper.categoryOf(e))
    }

    @Test
    fun fallbackCategoryIsLowerBodyWhenQuadsDominant() {
        val e = ex("weird-unknown-exercise", muscles = listOf("Quads"))
        assertEquals("Lower Body", PadelMapper.categoryOf(e))
    }

    @Test
    fun coreByMuscleWhenNoKeyword() {
        val e = ex("mystery-move", muscles = listOf("Core", "Obliques"))
        assertEquals("Core", PadelMapper.categoryOf(e))
    }
}
