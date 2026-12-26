package id.padel.shared.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/**
 * Dipasang sekali di root: memantau antrean URL dan membukanya via
 * [openUrl] platform (fungsi biasa, aman dari efek).
 */
@Composable
fun LaunchedUrlWatcher() {
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(200)
            UrlPending.poll()?.let { openUrl(it) }
        }
    }
}
