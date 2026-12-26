package id.padel.shared.ui.platform

/**
 * Antrean URL yang akan dibuka. Callback klik tidak boleh composable,
 * jadi URL dimasukkan di sini lalu [LaunchedUrlWatcher] membukanya di efek.
 */
object UrlPending {
    private val queue = ArrayDeque<String>()

    fun open(url: String) {
        queue.addLast(url)
    }

    fun poll(): String? = queue.removeFirstOrNull()
}
