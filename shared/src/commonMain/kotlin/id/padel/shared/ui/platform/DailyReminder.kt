package id.padel.shared.ui.platform

/**
 * Pengingat harian lokal (tanpa server/push).
 * Android = AlarmManager + BroadcastReceiver; iOS = UNUserNotificationCenter;
 * JVM = no-op (untuk test).
 */
expect object DailyReminder {
    fun schedule(hour: Int, minute: Int)
    fun cancel()

    /** Minta izin notifikasi (Android 13+ / iOS). true bila boleh menjadwalkan. */
    fun requestPermission(onResult: (Boolean) -> Unit)
}
