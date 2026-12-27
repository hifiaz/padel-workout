package id.padel.shared.ui.player

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKWebView

/**
 * Pemain 3D iOS: WKWebView ke web player TalktoFit dengan hash deep-link
 * `#<id>/<sex>`. Dibuat ulang hanya saat id+sex berubah (cache by id+sex).
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ThreeDPlayer(
    model: PlayerModel,
    sex: PlayerSex,
    playing: Boolean,
    speed: Float,
    showMistake: PlayerMistake?,
    modifier: Modifier,
) {
    val url = remember(model.id, sex) { PlayerModel.webUrl(model, sex) }
    val webView = remember(model.id, sex) {
        WKWebView().apply {
            loadRequest(NSURLRequest.requestWithURL(NSURL(string = url)))
        }
    }
    UIKitView(
        factory = { webView },
        modifier = modifier.fillMaxSize(),
    )
}

/** iOS selalu bisa: pemain web WKWebView. */
@Composable
actual fun canPlay3d(exerciseId: String): Boolean = true

/** iOS selalu bisa (web player). */
@Composable
actual fun canPlaySex(exerciseId: String, sex: PlayerSex): Boolean = true
