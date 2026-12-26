package id.padel.shared.data

import id.padel.shared.data.model.Exercise
import id.padel.shared.data.source.CatalogDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository katalog in-memory: load sekali, query sering.
 * Semua latihan 680 tersedia; clip 3D hanya untuk subset yang di-bundle.
 */
class ExerciseCatalog(private val source: CatalogDataSource) {

    private val exercisesFlow = MutableStateFlow<List<Exercise>?>(null)

    /** null = masih loading, else daftar latihan. */
    val exercises: StateFlow<List<Exercise>?> = exercisesFlow

    val categories: List<String> = PadelMapper.CATEGORIES

    suspend fun loadIfNeeded() {
        if (exercisesFlow.value == null) {
            exercisesFlow.value = CatalogParser.parse(source.loadJson())
        }
    }

    suspend fun getAll(): List<Exercise> {
        loadIfNeeded()
        return exercisesFlow.value.orEmpty()
    }

    suspend fun getById(id: String): Exercise? = getAll().firstOrNull { it.id == id }

    suspend fun search(query: String): List<Exercise> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return getAll()
        return getAll().filter { e ->
            q.split(Regex("\\s+")).all { word ->
                e.id.lowercase().contains(word) ||
                    e.name.lowercase().contains(word) ||
                    e.muscleNames.any { it.lowercase().contains(word) }
            }
        }
    }

    suspend fun byCategory(category: String): List<Exercise> =
        getAll().filter { PadelMapper.categoryOf(it) == category }

    suspend fun byTag(tag: PadelTag): List<Exercise> =
        getAll().filter { tag in PadelMapper.tagsOf(it) }

    suspend fun byEquipment(equipment: String): List<Exercise> =
        getAll().filter { PadelMapper.equipmentOf(it) == equipment }

    suspend fun allMuscleNames(): List<String> =
        getAll().flatMap { it.muscleNames }.distinct().sorted()

    companion object {
        /** Id latihan yang clip 3D-nya di-bundle di assets (subset padel). */
        val BUNDLED_CLIP_IDS: Set<String> = setOf(
            // Lower body power & lateral
            "bodyweight-squat", "bodyweight-alternating-lateral-lunge", "dumbbell-lateral-lunge",
            "jump-squats", "box-jump", "forward-lunge", "walking-lunge", "cossack-squat",
            "dumbbell-cossack-squat", "single-leg-hop", "pogo-hops", "broad-jump",
            "suspension-assisted-lateral-lunge", "timed-side-hop-test",
            // Core rotation & stability
            "front-plank-on-elbows", "hand-plank", "elbow-side-plank", "dumbbell-side-plank",
            "copenhagen-plank", "pallof-press", "cable-pallof-press", "cable-wood-chopper",
            "band-wood-chopper", "bodyweight-russian-twist", "dumbbell-russian-twist",
            "hollow-body-hold", "medicine-ball-throw", "kettlebell-swing", "rkc-plank",
            "quadruped-thoracic-rotation", "walking-lunge-with-twist",
            // Shoulder health
            "band-external-rotation", "cable-external-rotation", "band-internal-rotation-endurance-test",
            "band-row", "cable-single-arm-neutral-grip-row", "inverted-row", "suspension-row",
            "band-glute-bridge", "glute-bridge",
            // Strength
            "dumbbell-goblet-squat", "kettlebell-goblet-squat", "dumbbell-bulgarian-split-squat",
            "kettlebell-romanian-deadlift", "single-leg-dumbbell-romanian-deadlift",
            "dumbbell-farmer-carry", "kettlebell-suitcase-carry", "dumbbell-suitcase-carry",
            "kettlebell-swing", "push-up", "burpee", "jump-rope", "jumping-jack",
            // Mobility
            "worlds-greatest-stretch", "spiderman-stretch", "adductor-groin-stretch",
            "open-book-rotation", "90-90-hip-switches", "hip-circles", "hip-hinge-drill",
            "leg-swings-front-to-back", "suspension-half-kneeling-hip-flexor-stretch",
            "bodyweight-squat-to-stand", "standing-wall-shoulder-opening-stretch",
        )
    }
}
