package com.example.replit_smish



import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (message in messages) {
            val sender = message.originatingAddress ?: "Unknown"
            val body   = message.messageBody        ?: continue

            val classifier = SmishingClassifier(context)
            val result     = classifier.classify(body).uppercase()
            classifier.close()

            // Log in repository (updates dashboard stats)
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