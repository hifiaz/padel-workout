package id.padel.shared.domain

import id.padel.shared.data.ExerciseCatalog
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.model.Exercise
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.data.repo.WorkoutRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Satu baris latihan di workout tersimpan. */
@Serializable
data class WorkoutEntry(
    val exerciseId: String,
    val sets: Int,
    val repsOrSeconds: String,
    val restSeconds: Int,
)

/** Codec entriesJson untuk kolom workout.entriesJson. */
object EntriesCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(entries: List<WorkoutEntry>): String = json.encodeToString(entries)

    fun decode(raw: String): List<WorkoutEntry> =
        try {
            json.decodeFromString(raw)
        } catch (_: Exception) {
            emptyList()
        }
}

/** Ringkasan untuk dashboard. */
data class HomeSummary(
    val workoutCount: Int,
    val totalSeconds: Long?,
    val recommendedProgramId: String?,
    val favoriteCount: Int,
)

/** Ambil semua latihan (memuat katalog bila perlu). */
class GetExercises(private val catalog: ExerciseCatalog) {
    suspend operator fun invoke(): List<Exercise> = catalog.getAll()
}

/** Cari latihan berdasarkan kata kunci. */
class SearchExercises(private val catalog: ExerciseCatalog) {
    suspend operator fun invoke(query: String): List<Exercise> = catalog.search(query)
}

/** Detail satu latihan. */
class GetExerciseDetail(private val catalog: ExerciseCatalog) {
    suspend operator fun invoke(exerciseId: String): Exercise? = catalog.getById(exerciseId)
}

/** Daftar program padel + detail satu program. */
class GetPrograms {
    fun all(): List<PadelProgram> = padelPrograms()
    fun byId(id: String): PadelProgram? = all().firstOrNull { it.id == id }
}

/** Ringkasan home: progress + rekomendasi sesuai level. */
class GetHomeSummary(
    private val workouts: WorkoutRepository,
    private val settings: SettingsRepository,
) {
    suspend operator fun invoke(): HomeSummary {
        val count = workouts.workoutCount().first()
        val total = workouts.totalVolumeSeconds().first()
        val favCount = workouts.favoriteIds().first().size
        return HomeSummary(
            workoutCount = count,
            totalSeconds = total,
            recommendedProgramId = recommendFor(settings.level.value),
            favoriteCount = favCount,
        )
    }

    fun recommendFor(level: PlayerLevel): String = when (level) {
        PlayerLevel.BEGINNER -> "warmup-mobility"
        PlayerLevel.INTERMEDIATE -> "core-rotation-stability"
        PlayerLevel.ADVANCED -> "lower-body-power-lateral"
    }
}

/** Toggle favorit. */
class ToggleFavorite(private val workouts: WorkoutRepository) {
    operator fun invoke(exerciseId: String) = workouts.toggleFavorite(exerciseId)
}
