package id.padel.shared.ui.platform

import android.content.Intent
import android.net.Uri

private var appContext: android.content.Context? = null

/** Dipanggil dari androidApp saat start (Application.onCreate). */
fun initOpenUrl(context: android.content.Context) {
    appContext = context.applicationContext
}

actual fun openUrl(url: String) {
    val context = appContext ?: return
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
