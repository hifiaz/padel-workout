package id.padel.shared.data.model

import kotlinx.serialization.Serializable

/** Satu otot yang terlibat dalam latihan, dengan porsinya (0..1). */
@Serializable
data class MuscleRef(
    val name: String,
    val share: Double = 1.0,
)

/** Kesalahan form yang umum pada latihan ini. */
@Serializable
data class Mistake(
    val id: String,
    val label: String,
    val region: String? = null,
)

/**
 * Satu latihan dari catalog.json TalktoFit.
 * Skema asli: id, name, muscles[{name, share}], mistakes[{id, label, region}], frames, fps, set.
 */
@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val muscles: List<MuscleRef> = emptyList(),
    val mistakes: List<Mistake> = emptyList(),
    val frames: Int = 0,
    val fps: Int = 30,
    val set: String? = null,
) {
    val muscleNames: List<String> get() = muscles.map { it.name }

    val dominantMuscle: String? get() = muscles.maxByOrNull { it.share }?.name
}
