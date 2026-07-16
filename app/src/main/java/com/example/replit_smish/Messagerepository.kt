package com.example.replit_smish


import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Central source of message data for the dashboard and inbox.
 *
 * Summary counters are saved in SharedPreferences so they remain after the app
 * closes. The full message list is currently in memory only, so it resets when
 * the app process is restarted. A database such as Room would replace this in a
 * production version.
 */
class MessageRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("phishing_shield_prefs", Context.MODE_PRIVATE)

    // Persisted counters
    var totalScanned: Int
        get() = prefs.getInt("total_scanned", 0)
        private set(v) = prefs.edit().putInt("total_scanned", v).apply()

    var totalBlocked: Int
        get() = prefs.getInt("total_blocked", 0)
        private set(v) = prefs.edit().putInt("total_blocked", v).apply()

    // In-memory message list (pre-seeded with demo data)
    private val messages: CopyOnWriteArrayList<MessageItem> = CopyOnWriteArrayList(seedMessages())

    fun getAllMessages(): List<MessageItem> = messages.toList()

    fun getRecentActivity(limit: Int = 6): List<ActivityItem> =
        messages.take(limit).map { msg ->
            ActivityItem(
                sender  = msg.sender,
                preview = msg.preview,
                time    = msg.time,
                threat  = msg.threat,
            )
        }

    /**
     * Converts a classifier result into a display item, inserts it at the top of
     * the inbox, and updates the dashboard totals. New messages are inserted at
     * index zero because the UI presents the most recent activity first.
     */
    fun addMessage(sender: String, body: String, label: String) {
        val threat = ThreatLevel.fromClassifierLabel(label)
        val initial = sender.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
        val item = MessageItem(
            id         = System.currentTimeMillis(),
            initial    = initial,
            name       = sender,
            sender     = sender,
            preview    = body.take(80),
            time       = timeNow(),
            threat     = threat,
            threatType = threatTypeLabel(label),
        )
        messages.add(0, item)
        totalScanned += 1
        if (threat == ThreatLevel.DANGER || threat == ThreatLevel.SUSPICIOUS) {
            totalBlocked += 1
        }
    }

    /** Records a manual scan using the same storage path as incoming messages. */
    fun recordManualCheck(body: String, label: String) {
        addMessage("Manual check", body, label)
    }

    /**
     * Stores a sender selected by the user. This records the block decision for
     * future filtering; it does not yet block messages at Android system level.
     */
    fun markBlocked(sender: String) {
        // Future: store blocked senders in prefs for filtering
        prefs.edit().putStringSet(
            "blocked_senders",
            (prefs.getStringSet("blocked_senders", emptySet()) ?: emptySet()) + sender
        ).apply()
    }

    // -------------------------------------------------------------------------

    private fun timeNow(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    private fun threatTypeLabel(label: String): String = when (label.uppercase()) {
        "SCAM" -> "Phishing / Smishing"
        "SPAM" -> "Spam"
        else   -> ""
    }

    private fun seedMessages(): List<MessageItem> = listOf(
        MessageItem(1L, "S", "SBI Alert",     "AD-SBIINB",       "Your account has been locked due to suspicious activity...", "10:42 AM", ThreatLevel.DANGER,     "Bank Impersonation"),
        MessageItem(2L, "#", "Unknown",       "+91 9987654321",  "Hi, I have a package delivery for you. Please confirm...",  "09:15 AM", ThreatLevel.SUSPICIOUS,  "Unknown Link"),
        MessageItem(3L, "Z", "Zomato",        "VK-ZOMATO",       "Your order from Meghna Foods is out for delivery!",          "Yesterday",ThreatLevel.SAFE,        ""),
        MessageItem(4L, "K", "Kotak Bank",    "MD-KOTAKB",       "KYC pending. Update PAN via link to avoid account freeze.",  "Yesterday",ThreatLevel.SUSPICIOUS,  "Urgency Detected"),
        MessageItem(5L, "A", "Amazon Promo",  "TX-AMAZON",       "Claim your free iPhone 15 Pro Max. Click http://amz...",     "Mon",      ThreatLevel.DANGER,     "Phishing Link"),
        MessageItem(6L, "S", "Swiggy",        "JD-SWIGGY",       "OTP for your login is 482910. Valid for 5 minutes.",         "Mon",      ThreatLevel.SAFE,        ""),
        MessageItem(7L, "#", "Unknown",       "+91 8888888888",  "Earn Rs.5000 daily working from home. DM me for info.",      "Sun",      ThreatLevel.SUSPICIOUS,  "Scam Pattern"),
        MessageItem(8L, "M", "Mom",           "Mom",             "Call me when you are free.",                                 "Sun",      ThreatLevel.SAFE,        ""),
    )

    companion object {
        @Volatile private var instance: MessageRepository? = null
        fun getInstance(context: Context): MessageRepository =
            instance ?: synchronized(this) {
                instance ?: MessageRepository(context.applicationContext).also { instance = it }
            }
    }
}
