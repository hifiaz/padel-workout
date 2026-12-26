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
    speed: Float,
    showMistake: PlayerMistake?,
    modifier: Modifier = Modifier,
)
