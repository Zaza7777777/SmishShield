package com.example.replit_smish


import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Detection cannot read notification content until the user enables this access.
        if (!NotificationListenerHelper.isEnabled(this)) {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }

        classifier = SmishingClassifier(this)

        setupEdgeToEdgeInsets()
        setupGaugeAnimation()
        setupActivityFeed()
        setupStatCards()
        setupFab()
        updateStats()
    }

    /**
     * The header, scroll content and FAB are positioned with fixed offsets inside
     * a CoordinatorLayout rather than anchored to one another, so each one needs
     * the system bar insets added to its own base offset to stay in sync once the
     * header grows to cover the status bar.
     */
    private fun setupEdgeToEdgeInsets() {
        val topBar = findViewById<View>(R.id.topBar)
        val scrollContent = findViewById<View>(R.id.scrollContent)
        val fab = findViewById<View>(R.id.fabScan)

        val topBarBasePaddingTop = topBar.paddingTop
        val scrollBaseTopMargin = (scrollContent.layoutParams as CoordinatorLayout.LayoutParams).topMargin
        val scrollBaseBottomMargin = (scrollContent.layoutParams as CoordinatorLayout.LayoutParams).bottomMargin
        val fabBaseBottomMargin = (fab.layoutParams as CoordinatorLayout.LayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainRoot)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            topBar.updatePadding(top = topBarBasePaddingTop + bars.top)

            (scrollContent.layoutParams as CoordinatorLayout.LayoutParams).apply {
                topMargin = scrollBaseTopMargin + bars.top
                bottomMargin = scrollBaseBottomMargin + bars.bottom
            }
            scrollContent.requestLayout()

            (fab.layoutParams as CoordinatorLayout.LayoutParams).bottomMargin =
                fabBaseBottomMargin + bars.bottom
            fab.requestLayout()

            insets
        }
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

    /** Each totals card jumps to the inbox pre-filtered to the category it summarizes. */
    private fun setupStatCards() {
        findViewById<View>(R.id.cardScanned).setOnClickListener {
            startActivity(Intent(this, InboxActivity::class.java))
        }
        findViewById<View>(R.id.cardBlocked).setOnClickListener {
            val intent = Intent(this, InboxActivity::class.java)
                .putExtra(InboxActivity.EXTRA_FILTER, ThreatLevel.DANGER.name)
            startActivity(intent)
        }
        findViewById<View>(R.id.cardSafe).setOnClickListener {
            val intent = Intent(this, InboxActivity::class.java)
                .putExtra(InboxActivity.EXTRA_FILTER, ThreatLevel.SAFE.name)
            startActivity(intent)
        }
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
