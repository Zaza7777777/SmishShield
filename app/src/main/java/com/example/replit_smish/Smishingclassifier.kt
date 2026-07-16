package com.example.replit_smish

import android.content.Context

/**
 * Performs the current local smishing check.
 *
 * This version intentionally uses a small set of text patterns instead of the
 * bundled ONNX model. Keeping the rule set here makes the Android message flow
 * easy to test while model inference is added later.
 */
class SmishingClassifier(context: Context) {

    @Suppress("unused")
    private val appContext = context.applicationContext

    /**
     * Looks for phrases commonly used in phishing and promotional messages.
     * Scam signals take priority because a message can contain both a link and
     * promotional wording, but a suspicious link is the more serious result.
     * Returns HAM for messages that do not match a known pattern.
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
