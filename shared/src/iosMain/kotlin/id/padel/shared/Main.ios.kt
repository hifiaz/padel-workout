package id.padel.shared

import androidx.compose.ui.window.ComposeUIViewController
import id.padel.shared.di.iosModule
import id.padel.shared.di.sharedModule
import id.padel.shared.ui.AppRoot
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

/** Dipanggil dari Swift sebelum membuat UI: start Koin (shared + ios). */
fun doInitKoinIos() {
    startKoin {
        modules(sharedModule(), iosModule())
    }
}

/** Root Compose Multiplatform view controller untuk SwiftUI. */
@Suppress("FunctionName")
fun MainViewController(): UIViewController =
    ComposeUIViewController(configure = { enforceStrictPlistSanityCheck = false }) { AppRoot() }
