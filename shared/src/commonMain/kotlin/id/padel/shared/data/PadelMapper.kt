package id.padel.shared.data

import id.padel.shared.data.model.Exercise

/** Tag khusus kebutuhan padel. */
enum class PadelTag {
    LATERAL,
    ROTATIONAL,
    SINGLE_LEG,
    EXPLOSIVE,
    INJURY_PREVENTION,
}

/**
 * Lapisan pemetaan padel di atas data mentah TalktoFit
 * (yang tidak punya kategori/tag/peralatan).
 * Aturan keyword atas id + otot dominan; urutan pengecekan penting.
 */
object PadelMapper {

    val CATEGORIES = listOf(
        "Lower Body", "Core", "Shoulder", "Upper Body", "Power", "Lateral", "Mobility",
    )

    private val mobilityKeys = listOf(
        "stretch", "mobility", "worlds-greatest", "spiderman", "open-book",
        "prone-press-up", "hip-circles", "90-90", "thomas-test", "rock", "prying",
    )

    private val shoulderRaiseKeys = listOf("lateral-raise", "lateral raise", "lateral-raises")

    private val lateralKeys = listOf(
        "lateral", "cossack", "curtsy", "side-hop", "abduction",
    )

    private val powerKeys = listOf(
        "jump", "hop", "throw", "clean", "snatch", "burpee", "sprint", "depth",
        "tuck", "broad", "jerk", "push-press", "swing", "pogo", "box-jump", "box-squat",
    )

    private val coreKeys = listOf(
        "plank", "pallof", "chop", "chopper", "twist", "hollow", "suitcase", "carry",
        "renegade", "sit-up", "copenhagen", "dead-bug", "bird-dog", "torso", "russian-twist",
    )

    private val shoulderKeys = listOf(
        "shoulder", "delt", "external-rotation", "internal-rotation", "cuban",
        "upright-row", "face-pull", "wall-slide", "scarecrow", "bradford", "rotator",
    )

    private val lowerKeys = listOf(
        "squat", "lunge", "deadlift", "hip-thrust", "hip-bridge", "glute", "calf",
        "step-up", "step-down", "leg-press", "split-squat", "pistol", "nordic",
        "hip-hinge", "knee", "adductor", "hip-abduction", "calf-raise",
    )

    private val upperKeys = listOf(
        "bench-press", "chest-press", "row", "curl", "fly", "pulldown", "pull-up",
        "dip", "shrug", "press", "chest", "tricep", "bicep", "preacher",
    )

    private val equipmentRules = listOf(
        "smith-machine" to "machine",
        "hammer-strength" to "machine",
        "lever" to "machine",
        "medicine-ball" to "medicine-ball",
        "kettlebell" to "kettlebell",
        "trap-bar" to "barbell",
        "ez-bar" to "barbell",
        "barbell" to "barbell",
        "dumbbell" to "dumbbell",
        "cable" to "cable",
        "suspension" to "suspension",
        "machine" to "machine",
        "band" to "band",
        "bodyweight" to "bodyweight",
    )

    fun categoryOf(exercise: Exercise): String {
        val text = exercise.id.lowercase()
        val muscles = exercise.muscleNames.map { it.lowercase() }
        val dominant = exercise.dominantMuscle?.lowercase().orEmpty()

        return when {
            containsAny(text, mobilityKeys) -> "Mobility"
            containsAny(text, shoulderRaiseKeys) -> "Shoulder"
            containsAny(text, lateralKeys) -> "Lateral"
            containsAny(text, powerKeys) -> "Power"
            containsAny(text, coreKeys) -> "Core"
            containsAny(text, shoulderKeys) -> "Shoulder"
            containsAny(text, lowerKeys) -> "Lower Body"
            containsAny(text, upperKeys) -> "Upper Body"

            "core" in muscles || "obliques" in muscles -> "Core"
            "lower back" in muscles -> "Core"
            listOf("front delts", "side delts", "rear delts").any { it in muscles } -> "Shoulder"
            listOf("chest", "lats", "biceps", "triceps", "upper back", "traps", "forearms", "neck")
                .any { it in muscles } -> "Upper Body"
            listOf("quads", "glutes", "hamstrings", "calves", "adductors", "hip flexors", "abductors", "tibialis")
                .any { it in muscles } || dominant.contains("delt") -> "Lower Body"

            else -> "Lower Body"
        }
    }

    fun tagsOf(exercise: Exercise): Set<PadelTag> {
        val text = exercise.id.lowercase()
        val tags = mutableSetOf<PadelTag>()

        val isLateralRaise = containsAny(text, shoulderRaiseKeys)
        if (!isLateralRaise && containsAny(text, lateralKeys)) tags += PadelTag.LATERAL
        if (containsAny(text, listOf("pallof", "chop", "chopper", "twist", "rotation", "rotational", "rotate", "russian-twist", "open-book", "throw"))) {
            tags += PadelTag.ROTATIONAL
        }
        if (containsAny(text, listOf("single-leg", "single-legged", "pistol", "split-squat", "bulgarian", "step-up", "step-down", "lunge", "hop", "curtsy", "cossack", "kickstand"))) {
            tags += PadelTag.SINGLE_LEG
        }
        if (containsAny(text, powerKeys)) tags += PadelTag.EXPLOSIVE
        if (containsAny(text, listOf("copenhagen", "nordic", "eccentric", "external-rotation", "internal-rotation", "pallof", "face-pull"))) {
            tags += PadelTag.INJURY_PREVENTION
        }
        return tags
    }

    fun equipmentOf(exercise: Exercise): String {
        val text = exercise.id.lowercase()
        for ((keyword, equipment) in equipmentRules) {
            if (keyword in text) return equipment
        }
        return "other"
    }

    private fun containsAny(text: String, keywords: List<String>) = keywords.any { it in text }
}
