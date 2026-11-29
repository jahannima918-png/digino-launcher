package com.digino.launcher
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
class NotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val e = sbn.notification.extras
        getSharedPreferences("launcher_settings", MODE_PRIVATE).edit()
            .putString("last_notification_title", e.getCharSequence("android.title")?.toString().orEmpty())
            .putString("last_notification_message", e.getCharSequence("android.text")?.toString().orEmpty())
            .apply()
    }
}
