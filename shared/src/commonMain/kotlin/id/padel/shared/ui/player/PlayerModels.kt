package id.padel.shared.ui.player

import id.padel.shared.data.model.Exercise

/** Kelamin model 3D. */
enum class PlayerSex { MALE, FEMALE }

/** Satu kesalahan form yang bisa ditampilkan pemain 3D. */
data class PlayerMistake(
    val id: String,
    val label: String,
    val region: String,
)

/** Model netral platform untuk pemain 3D; diubah ke tipe AAR/WebView di actual. */
data class PlayerModel(
    val id: String,
    val name: String,
    val frames: Int,
    val fps: Int,
    val muscleNames: List<String>,
    val mistakes: List<PlayerMistake>,
) {
    fun mistakeById(id: String): PlayerMistake? = mistakes.firstOrNull { it.id == id }

    companion object {
        /** Deep-link web player (fallback iOS + Android < 31 / onError). */
        fun webUrl(model: PlayerModel, sex: PlayerSex): String =
            "https://cihataykas.github.io/talktofit-3d-exercises/#${model.id}/" +
                if (sex == PlayerSex.FEMALE) "female" else "male"
    }
}

/** Peta model katalog -> model player. */
fun Exercise.toPlayerModel(): PlayerModel = PlayerModel(
    id = id,
    name = name,
    frames = frames,
    fps = fps,
    muscleNames = muscles.map { it.name },
    mistakes = mistakes.map { PlayerMistake(it.id, it.label, it.region ?: "") },
)
