package com.example.replit_smish



import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationListener : NotificationListenerService() {

    private val smsPackages = setOf(
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms",
        "com.whatsapp",
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in smsPackages) return

        val extras  = sbn.notification.extras
        val text    = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val title   = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Unknown"

        if (MessageRepository.getInstance(this).isBlocked(title)) return

        val classifier = SmishingClassifier(this)
        val result     = classifier.classify(text).uppercase()
        classifier.close()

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
