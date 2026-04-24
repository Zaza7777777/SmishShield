package com.example.replit_smish



import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationListener : NotificationListenerService() {

    private val smsPackages = setOf(
        "com.google.android.apps.messaging",  // Google Messages
        "com.samsung.android.messaging",       // Samsung Messages
        "com.android.mms",                     // Stock SMS
        "com.whatsapp",                        // WhatsApp
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in smsPackages) return

        val extras  = sbn.notification.extras
        val text    = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val title   = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Unknown"

        val classifier = SmishingClassifier(this)
        val result     = classifier.classify(text).uppercase()
        classifier.close()

        // Log in repository (updates dashboard stats)
        MessageRepository.getInstance(this).addMessage(title, text, result)

        if (result == "SCAM" || result == "SPAM") {
            val intent = Intent(this, WarningActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("message", text)
                putExtra("sender",  title)
                putExtra("result",  result)
            }
            startActivity(intent)
        }
    }
}