package com.example.replit_smish



/**
 * Shared threat categories used by the repository, adapters, and screen filters.
 * Keeping them in one enum prevents each screen from using different labels for
 * the same classifier result.
 */
enum class ThreatLevel {
    SAFE, SUSPICIOUS, DANGER,
    /** Sentinel value used only in InboxActivity filter — means "show all" */
    ALL;

    companion object {
        /** Maps the classifier's text result to the category used by the UI. */
        fun fromClassifierLabel(label: String): ThreatLevel = when (label.uppercase()) {
            "HAM"  -> SAFE
            "SPAM" -> SUSPICIOUS
            "SCAM" -> DANGER
            else   -> SAFE
        }
    }
}

/** Row shown in the Dashboard activity feed */
data class ActivityItem(
    val sender: String,
    val preview: String,
    val time: String,
    val threat: ThreatLevel,
)

/** Full message shown in the Inbox */
data class MessageItem(
    val id: Long,
    val initial: String,
    val name: String,
    val sender: String,
    val preview: String,
    val time: String,
    val threat: ThreatLevel,
    val threatType: String,   // e.g. "Bank Impersonation", "" for safe
)
