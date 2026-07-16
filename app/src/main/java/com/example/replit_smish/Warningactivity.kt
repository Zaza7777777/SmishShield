package com.example.replit_smish

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Displays the details of a risky message and explains why the user should be
 * cautious. It is opened by either automatic message-detection route or when a
 * message is selected from the inbox.
 */
class WarningActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_warning)

        val message = intent.getStringExtra("message") ?: ""
        val sender = intent.getStringExtra("sender") ?: "Unknown"
        val result = intent.getStringExtra("result") ?: "SCAM"

        bindViews(message, sender, result)
        animatePingRing()
    }

    private fun bindViews(message: String, sender: String, result: String) {
        val tvTitle = findViewById<TextView>(R.id.tvWarningTitle)
        val tvSender = findViewById<TextView>(R.id.tvSender)
        val tvMessage = findViewById<TextView>(R.id.tvWarningMessage)
        val tvAdvice = findViewById<TextView>(R.id.tvAdvice)
        val btnUnderstood = findViewById<Button>(R.id.btnDelete)
        val btnDismiss = findViewById<Button>(R.id.btnDismiss)

        if (result == "SCAM" || result == ThreatLevel.DANGER.name) {
            tvTitle.text = "Smishing Attack Detected!"
            tvAdvice.text = "This message appears to be a phishing attack trying to steal your personal information. Do not click any links or reply."
        } else {
            tvTitle.text = "Spam Message Detected!"
            tvAdvice.text = "This message appears to be unwanted spam. Be cautious about clicking any links."
        }

        tvSender.text = "From: $sender"
        tvMessage.text = message

        btnUnderstood.setOnClickListener {
            // Record the user's decision; system-level blocking is not implemented yet.
            MessageRepository.getInstance(this).markBlocked(sender)
            finish()
        }
        btnDismiss.setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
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
