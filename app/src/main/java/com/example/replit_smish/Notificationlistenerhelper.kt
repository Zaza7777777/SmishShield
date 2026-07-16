package com.example.replit_smish



import android.content.Context
import android.provider.Settings

/** Contains the notification-access check used before automatic detection starts. */
object NotificationListenerHelper {
    fun isEnabled(context: Context): Boolean {
        // Android stores enabled listener components in one system settings string.
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )
        return flat?.contains(context.packageName) == true
    }
}
