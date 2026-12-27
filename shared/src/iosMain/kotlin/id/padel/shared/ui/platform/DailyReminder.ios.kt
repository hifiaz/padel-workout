package id.padel.shared.ui.platform

import id.padel.shared.ui.strings.Strings
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

actual object DailyReminder {
    private const val ID = "padel_daily_reminder"

    actual fun schedule(hour: Int, minute: Int) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(ID))
        val components = NSDateComponents().apply {
            this.hour = hour.coerceIn(0, 23).toLong()
            this.minute = minute.coerceIn(0, 59).toLong()
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, true)
        val content = UNMutableNotificationContent().apply {
            setTitle(Strings.reminderNotifTitle)
            setBody(Strings.reminderNotifBody)
            setSound(UNNotificationSound.defaultSound)
        }
        center.addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(ID, content, trigger),
            withCompletionHandler = null,
        )
    }

    actual fun cancel() {
        UNUserNotificationCenter.currentNotificationCenter()
            .removePendingNotificationRequestsWithIdentifiers(listOf(ID))
    }

    actual fun requestPermission(onResult: (Boolean) -> Unit) {
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(
                options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
            ) { granted, _ -> onResult(granted) }
    }
}
