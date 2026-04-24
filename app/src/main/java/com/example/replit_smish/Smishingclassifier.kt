package com.example.replit_smish

import android.content.Context

/**
 * Lightweight local classifier used while the app wiring is being stabilized.
 */
class SmishingClassifier(context: Context) {

    @Suppress("unused")
    private val appContext = context.applicationContext

    /**
     * Classifies [message] and returns "HAM", "SPAM", or "SCAM".
     */
    fun classify(message: String): String {
        val normalized = message.lowercase()

        val scamSignals = listOf(
            "verify your account",
            "account locked",
            "urgent action",
            "click here",
            "update kyc",
            "suspended",
            "confirm your identity",
            "otp expired",
            "http://",
            "https://"
        )
        val spamSignals = listOf(
            "free",
            "win",
            "offer",
            "promo",
            "claim",
            "earn",
            "limited time",
            "bonus"
        )

        return when {
            scamSignals.any(normalized::contains) -> "SCAM"
            spamSignals.any(normalized::contains) -> "SPAM"
            else -> "HAM"
        }
    }

    fun close() = Unit
}
