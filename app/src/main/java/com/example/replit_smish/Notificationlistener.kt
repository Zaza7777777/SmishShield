package com.example.replit_smish



import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Main background entry point for message detection. Android sends this service
 * posted notifications after the user grants notification-listener access.
 */
class NotificationListener : NotificationListenerService() {

    private val smsPackages = setOf(
        "com.google.android.apps.messaging",  // Google Messages
        "com.samsung.android.messaging",       // Samsung Messages
        "com.android.mms",                     // Stock SMS
        "com.whatsapp",                        // WhatsApp
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Do not inspect unrelated app notifications, such as social media or email.
        if (sbn.packageName !in smsPackages) return

        val extras  = sbn.notification.extras
        val text    = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val title   = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Unknown"

        // The user has already dealt with this sender via "Block and close" — stop bothering them.
        if (MessageRepository.getInstance(this).isBlocked(title)) return

        // Notification text is classified immediately so risky messages can be flagged.
        val classifier = SmishingClassifier(this)
        val result     = classifier.classify(text).uppercase()
        classifier.close()

        // Save the result before showing an alert so dashboard and inbox stay in sync.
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
