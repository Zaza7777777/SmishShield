package com.example.replit_smish

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Displays the details of a message and explains the classifier's verdict. It
 * is opened either by automatic message-detection or when a message is
 * selected from the inbox, so it must render sensibly for every threat level —
 * not just the risky ones its name implies.
 */
class WarningActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_warning)

        applySystemBarPadding(findViewById(R.id.headerBar), top = true)
        applySystemBarPadding(findViewById(R.id.contentContainer), bottom = true)

        val message = intent.getStringExtra("message") ?: ""
        val sender = intent.getStringExtra("sender") ?: "Unknown"
        val result = intent.getStringExtra("result") ?: "SCAM"

        bindViews(message, sender, result)
        animatePingRing()
    }

    /**
     * The "result" extra arrives in two different shapes depending on the caller:
     * raw classifier labels (SCAM/SPAM/HAM) from automatic detection, or
     * [ThreatLevel] names (DANGER/SUSPICIOUS/SAFE) from the inbox. Normalize both
     * into one category so the screen doesn't need to know which sent it.
     */
    private fun categorize(result: String): ThreatLevel = when (result.uppercase()) {
        "SCAM", "DANGER" -> ThreatLevel.DANGER
        "HAM", "SAFE" -> ThreatLevel.SAFE
        else -> ThreatLevel.SUSPICIOUS // SPAM, SUSPICIOUS
    }

    private fun bindViews(message: String, sender: String, result: String) {
        val ivIcon = findViewById<ImageView>(R.id.ivWarningIcon)
        val ring = findViewById<View>(R.id.pingRing)
        val tvTitle = findViewById<TextView>(R.id.tvWarningTitle)
        val tvSender = findViewById<TextView>(R.id.tvSender)
        val tvMessage = findViewById<TextView>(R.id.tvWarningMessage)
        val tvAdvice = findViewById<TextView>(R.id.tvAdvice)
        val btnBlock = findViewById<Button>(R.id.btnDelete)
        val btnDismiss = findViewById<Button>(R.id.btnDismiss)

        when (categorize(result)) {
            ThreatLevel.DANGER -> {
                tvTitle.text = "Smishing Attack Detected!"
                tvAdvice.text = "This message appears to be a phishing attack trying to steal your personal information. Do not click any links or reply."
                ivIcon.setImageResource(R.drawable.ic_shield_alert)
                ivIcon.setColorFilter(0xFFEF4444.toInt())
                ring.background.setTint(0x55EF4444)
                btnBlock.visibility = View.VISIBLE
                btnBlock.text = "Block and close"
                btnDismiss.text = "Dismiss"
            }
            ThreatLevel.SUSPICIOUS -> {
                tvTitle.text = "Spam Message Detected!"
                tvAdvice.text = "This message appears to be unwanted spam. Be cautious about clicking any links."
                ivIcon.setImageResource(R.drawable.ic_shield_alert)
                ivIcon.setColorFilter(0xFFF59E0B.toInt())
                ring.background.setTint(0x55F59E0B)
                btnBlock.visibility = View.VISIBLE
                btnBlock.text = "Block and close"
                btnDismiss.text = "Dismiss"
            }
            else -> { // SAFE
                tvTitle.text = "Message Looks Safe"
                tvAdvice.text = "This message does not appear to be a threat. No action is needed."
                ivIcon.setImageResource(R.drawable.ic_shield_check)
                ivIcon.setColorFilter(0xFF22C55E.toInt())
                ring.background.setTint(0x5522C55E)
                // Blocking a sender the classifier trusts doesn't make sense here.
                btnBlock.visibility = View.GONE
                btnDismiss.text = "Close"
            }
        }

        tvSender.text = "From: $sender"
        tvMessage.text = message

        btnBlock.setOnClickListener { confirmBlock(sender) }
        btnDismiss.setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    /** Blocking silently ignores this sender from now on, so confirm before committing to it. */
    private fun confirmBlock(sender: String) {
        val icon = ContextCompat.getDrawable(this, R.drawable.ic_shield_alert)?.mutate()?.apply {
            setTint(0xFFEF4444.toInt())
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setIcon(icon)
            .setTitle("Block this sender?")
            .setMessage("You won't be alerted about messages from $sender again.")
            .setPositiveButton("Block") { _, _ ->
                MessageRepository.getInstance(this).markBlocked(sender)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(0xFFEF4444.toInt())
    }

    private fun animatePingRing() {
        val ring = findViewById<View>(R.id.pingRing)
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.6f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.6f)
        val alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 0.6f, 0f)
        ObjectAnimator.ofPropertyValuesHolder(ring, scaleX, scaleY, alpha).apply {
            duration = 1800
            repeatCount = ObjectAnimator.INFINITE
            start()
        }
    }
}
