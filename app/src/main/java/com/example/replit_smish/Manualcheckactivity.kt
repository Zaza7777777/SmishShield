package com.example.replit_smish

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/**
 * Lets a user paste or type a message that was not automatically detected.
 * The result is also saved to the repository so manual checks affect the same
 * dashboard statistics and inbox history as incoming messages.
 */
class ManualCheckActivity : AppCompatActivity() {

    private lateinit var classifier: SmishingClassifier

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manual_check)

        applySystemBarPadding(findViewById(R.id.headerBar), top = true)
        applySystemBarPadding(findViewById(R.id.contentContainer), bottom = true)

        classifier = SmishingClassifier(this)

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnCheck = findViewById<Button>(R.id.btnCheck)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val tvDescription = findViewById<TextView>(R.id.tvDescription)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        btnCheck.setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isEmpty()) {
                tvResult.text = "Please enter a message"
                tvResult.setTextColor(Color.GRAY)
                tvDescription.text = ""
                return@setOnClickListener
            }

            // Use the same classifier as the background message-detection routes.
            val label = classifier.classify(message).uppercase()

            when (label) {
                "HAM" -> {
                    tvResult.text = "SAFE"
                    tvResult.setTextColor(Color.parseColor("#4CAF50"))
                    tvDescription.text = "This message appears to be legitimate."
                }
                "SPAM" -> {
                    tvResult.text = "SPAM"
                    tvResult.setTextColor(Color.parseColor("#FF9800"))
                    tvDescription.text = "This message looks like unwanted promotion."
                }
                "SCAM" -> {
                    tvResult.text = "SCAM / SMISHING"
                    tvResult.setTextColor(Color.parseColor("#F44336"))
                    tvDescription.text = "Warning! This looks like a phishing attack."
                }
                else -> {
                    tvResult.text = "Unknown"
                    tvResult.setTextColor(Color.GRAY)
                    tvDescription.text = ""
                }
            }

            MessageRepository.getInstance(this).recordManualCheck(message, label)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        classifier.close()
    }
}
