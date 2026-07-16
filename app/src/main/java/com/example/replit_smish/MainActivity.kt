package com.example.replit_smish


import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Dashboard screen shown when the app opens. It presents detection totals,
 * recent activity, and entry points to the inbox and manual checker.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var classifier: SmishingClassifier
    private lateinit var activityAdapter: ActivityFeedAdapter

    // Sample data — in production this comes from a local DB (see MessageRepository)
    private val sampleActivity = listOf(
        ActivityItem("AD-SBIINB",  "Your SBI account has been locked. Click here...", "Just now",  ThreatLevel.DANGER),
        ActivityItem("+91 98765 43210", "Hey, are we still meeting at 5 PM today?",   "10m ago",   ThreatLevel.SAFE),
        ActivityItem("TX-AMAZON",  "Claim your free iPhone 15 Pro Max here...",        "1h ago",    ThreatLevel.DANGER),
        ActivityItem("VM-JIOINF",  "Recharge successful for Rs. 299. Ref: 89...",      "2h ago",    ThreatLevel.SAFE),
        ActivityItem("MD-KOTAKB",  "KYC pending. Update PAN via link to avoid...",     "3h ago",    ThreatLevel.SUSPICIOUS),
        ActivityItem("+91 88888 88888", "Earn Rs.5000 daily working from home.",       "5h ago",    ThreatLevel.SUSPICIOUS),
    )
//just checkingf
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Detection cannot read notification content until the user enables this access.
        if (!NotificationListenerHelper.isEnabled(this)) {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }

        classifier = SmishingClassifier(this)

        setupGaugeAnimation()
        setupActivityFeed()
        setupBottomNav()
        setupFab()
        updateStats()
    }

    /** Rotates the decorative gauge ring while this screen is visible. */
    private fun setupGaugeAnimation() {
        val ring = findViewById<View>(R.id.gaugeInnerRing)
        ObjectAnimator.ofFloat(ring, "rotation", 0f, 360f).apply {
            duration = 4000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }
    }

    private fun setupActivityFeed() {
        // Tapping a preview goes to the full inbox rather than a separate detail screen.
        activityAdapter = ActivityFeedAdapter(sampleActivity) { item ->
            startActivity(Intent(this, InboxActivity::class.java))
        }
        findViewById<RecyclerView>(R.id.rvActivityFeed).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = activityAdapter
            isNestedScrollingEnabled = false
        }

        findViewById<TextView>(R.id.tvViewAll).setOnClickListener {
            startActivity(Intent(this, InboxActivity::class.java))
        }
    }

    private fun setupBottomNav() {
        // Alerts currently shares the inbox because risky messages are filtered there.
        findViewById<BottomNavigationView>(R.id.bottomNav).setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home    -> true  // already here
                R.id.nav_inbox   -> { startActivity(Intent(this, InboxActivity::class.java)); true }
                R.id.nav_alerts  -> { startActivity(Intent(this, InboxActivity::class.java)); true }
                R.id.nav_settings -> true // TODO: SettingsActivity
                else -> false
            }
        }
        // Mark Home as selected
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_home
    }

    private fun setupFab() {
        // Lets users check text that did not arrive through a supported messaging app.
        findViewById<FloatingActionButton>(R.id.fabScan).setOnClickListener {
            startActivity(Intent(this, ManualCheckActivity::class.java))
        }
    }

    /** Reads the latest shared totals so the dashboard reflects newly checked messages. */
    private fun updateStats() {
        val repo = MessageRepository.getInstance(this)
        findViewById<TextView>(R.id.tvScannedCount).text  = repo.totalScanned.toString()
        findViewById<TextView>(R.id.tvBlockedCount).text  = repo.totalBlocked.toString()
        val safe = repo.totalScanned - repo.totalBlocked
        findViewById<TextView>(R.id.tvSafeCount).text     = if (safe >= 1000) "%.1fk".format(safe / 1000f) else safe.toString()
    }

    override fun onResume() {
        super.onResume()
        updateStats()
        // Refresh the activity feed from the repository
        activityAdapter.updateItems(MessageRepository.getInstance(this).getRecentActivity())
    }

    override fun onDestroy() {
        super.onDestroy()
        classifier.close()
    }
}
