package com.example.replit_smish



import android.content.Context
import android.provider.Settings

object NotificationListenerHelper {
    fun isEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )
        return flat?.contains(context.packageName) == true
    }
}
