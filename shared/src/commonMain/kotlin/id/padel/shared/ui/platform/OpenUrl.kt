package id.padel.shared.ui.platform

/** Buka URL di browser platform. Aman dipanggil dari callback non-composable. */
expect fun openUrl(url: String)
