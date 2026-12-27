package id.padel.shared.ui.platform

/** Stub JVM (test): tidak ada notifikasi. */
actual object DailyReminder {
    actual fun schedule(hour: Int, minute: Int) {}
    actual fun cancel() {}
    actual fun requestPermission(onResult: (Boolean) -> Unit) = onResult(false)
}
