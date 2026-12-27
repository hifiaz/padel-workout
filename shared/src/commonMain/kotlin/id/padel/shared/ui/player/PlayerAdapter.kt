package id.padel.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Pemain 3D lintas platform.
 * - Android: composable AAR TalktoFit (API 31+), fallback web bila klip
 *   tidak di-bundle atau onError.
 * - iOS: WKWebView ke web player (deep-link #id/sex).
 *
 * [showMistake] != null -> pemain menyorot kesalahan form (mode "wrong").
 */
@Composable
expect fun ThreeDPlayer(
    model: PlayerModel,
    sex: PlayerSex,
    playing: Boolean,
    speed: Float,
    showMistake: PlayerMistake?,
    modifier: Modifier = Modifier,
)

/**
 * Apakah latihan ini bisa langsung dimainkan 3D di platform ini?
 * Android: klip di-bundle di assets; iOS: selalu (web player); JVM: tidak.
 */
@Composable
expect fun canPlay3d(exerciseId: String): Boolean

/**
 * Apakah klip untuk kelamin tertentu tersedia secara native?
 * Android: hanya beberapa latihan yang punya klip female bundle.
 * iOS/JVM: selalu true (iOS memakai web player).
 */
@Composable
expect fun canPlaySex(exerciseId: String, sex: PlayerSex): Boolean
