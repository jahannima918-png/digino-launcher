package com.digino.launcher

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        val extras = sbn.notification.extras

        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val message = extras.getCharSequence("android.text")?.toString() ?: ""

        val prefs = getSharedPreferences(
            "launcher_settings",
            MODE_PRIVATE
        )

        prefs.edit()
            .putString("last_notification_title", title)
            .putString("last_notification_message", message)
            .putString("last_notification_package", sbn.packageName)
            .putLong("last_notification_time", System.currentTimeMillis())
            .apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Notification removed
    }
}
