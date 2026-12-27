package id.padel.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Stub JVM: pemain 3D hanya jalan di Android/iOS. */
@Composable
actual fun ThreeDPlayer(
    model: PlayerModel,
    sex: PlayerSex,
    playing: Boolean,
    speed: Float,
    showMistake: PlayerMistake?,
    modifier: Modifier,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text("3D player tidak tersedia di JVM: ${model.id}")
    }
}

/** JVM tidak punya pemain 3D. */
@Composable
actual fun canPlay3d(exerciseId: String): Boolean = false

/** JVM selalu false. */
@Composable
actual fun canPlaySex(exerciseId: String, sex: PlayerSex): Boolean = false
