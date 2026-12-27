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
        /** Semua 680 latihan kini punya klip 3D male di assets (female on-demand). */
        val BUNDLED_CLIP_IDS: Set<String> = setOf(
            // diisi dinamis dari katalog; dipertahankan untuk kompatibilitas.
        )
    }
}
