package com.example.replit_smish



import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

/**
 * Backup detection route for SMS broadcasts. NotificationListener is preferred,
 * but this receiver supports devices where an SMS broadcast is available.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (message in messages) {
            val sender = message.originatingAddress ?: "Unknown"
            val body   = message.messageBody        ?: continue

            // The user has already dealt with this sender via "Block and close" — stop bothering them.
            if (MessageRepository.getInstance(context).isBlocked(sender)) continue

            val classifier = SmishingClassifier(context)
            val result     = classifier.classify(body).uppercase()
            classifier.close()

            // Record every checked SMS so it appears in the app's message history.
            MessageRepository.getInstance(context).addMessage(sender, body, result)

            if (result == "SCAM" || result == "SPAM") {
                val warningIntent = Intent(context, WarningActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("message", body)
                    putExtra("sender",  sender)
                    putExtra("result",  result)
                }
                context.startActivity(warningIntent)
            }
        }
    }
}
