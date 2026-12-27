package id.padel.shared.ui.platform

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import id.padel.shared.ui.strings.Strings
import java.util.Calendar

private var appContext: Context? = null

/** Dipanggil dari androidApp saat Application.onCreate. */
fun initReminder(context: Context) {
    appContext = context.applicationContext
}

private const val CHANNEL_ID = "padel_reminder"
private const val REQUEST_CODE = 4201
private const val ACTION_REMIND = "id.padel.android.action.REMIND"

private fun pendingIntent(context: Context, hour: Int, minute: Int): PendingIntent {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_REMIND
        putExtra("hour", hour)
        putExtra("minute", minute)
    }
    return PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

private fun nextTriggerMillis(hour: Int, minute: Int): Long {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (target.timeInMillis <= now.timeInMillis) target.add(Calendar.DAY_OF_YEAR, 1)
    return target.timeInMillis
}

private fun hasPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

actual object DailyReminder {
    actual fun schedule(hour: Int, minute: Int) {
        val context = appContext ?: return
        if (!hasPermission(context)) return
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, h, m)
        val interval = AlarmManager.INTERVAL_DAY
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, nextTriggerMillis(h, m), interval, pi)
    }

    actual fun cancel() {
        val context = appContext ?: return
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        am.cancel(pendingIntent(context, 0, 0))
    }

    actual fun requestPermission(onResult: (Boolean) -> Unit) {
        val context = appContext
        onResult(context != null && hasPermission(context))
    }
}

/**
 * Menerima alarm harian lalu memposting notifikasi lokal.
 * Bisa dipanggil walau app belum dibuka setelah reboot (alarm dibatalkan reboot
 * sampai user membuka app lagi — pengingat dijadwalkan ulang di AppRoot).
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Pengingat harian", NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = open?.let {
            PendingIntent.getActivity(
                context,
                0,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, CHANNEL_ID)
        else @Suppress("DEPRECATION") Notification.Builder(context)
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(Strings.reminderNotifTitle)
            .setContentText(Strings.reminderNotifBody)
            .setAutoCancel(true)
            .apply { if (contentIntent != null) setContentIntent(contentIntent) }
            .build()
        runCatching { manager.notify(REQUEST_CODE, notification) }
    }
}
