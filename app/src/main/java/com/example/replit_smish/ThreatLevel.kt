package com.example.replit_smish



/** Unified threat level used across the whole app */
enum class ThreatLevel {
    SAFE, SUSPICIOUS, DANGER,
    /** Sentinel value used only in InboxActivity filter — means "show all" */
    ALL;

    companion object {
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