package com.example.replit_smish



enum class ThreatLevel {
    SAFE, SUSPICIOUS, DANGER,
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

data class ActivityItem(
    val sender: String,
    val preview: String,
    val time: String,
    val threat: ThreatLevel,
)

data class MessageItem(
    val id: Long,
    val initial: String,
    val name: String,
    val sender: String,
    val preview: String,
    val time: String,
    val threat: ThreatLevel,
    val threatType: String,
)
