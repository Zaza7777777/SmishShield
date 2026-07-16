package com.example.replit_smish


import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Shows all messages recorded during the current app session. Users can narrow
 * the list by threat level or search sender names and message text.
 */
class InboxActivity : AppCompatActivity() {

    private lateinit var messageAdapter: MessageAdapter
    private var allMessages: List<MessageItem> = emptyList()
    private var currentFilter = ThreatLevel.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inbox)

        allMessages = MessageRepository.getInstance(this).getAllMessages()

        setupToolbar()
        setupSearch()
        setupFilterChips()
        setupRecyclerView()
    }

    private fun setupToolbar() {
        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun setupSearch() {
        // Filter as the user types so they do not need a separate search button.
        findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters(s?.toString() ?: "")
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupFilterChips() {
        // Each chip represents the same threat values used when classifying a message.
        val chips = mapOf(
            R.id.chipAll        to ThreatLevel.ALL,
            R.id.chipDanger     to ThreatLevel.DANGER,
            R.id.chipSuspicious to ThreatLevel.SUSPICIOUS,
            R.id.chipSafe       to ThreatLevel.SAFE,
        )

        chips.forEach { (id, level) ->
            findViewById<TextView>(id).setOnClickListener {
                currentFilter = level
                updateChipStyles(chips.keys.toList(), id)
                applyFilters(findViewById<EditText>(R.id.etSearch).text.toString())
            }
        }
    }

    private fun updateChipStyles(allChipIds: List<Int>, activeId: Int) {
        // Only the selected filter chip should look active.
        allChipIds.forEach { id ->
            val chip = findViewById<TextView>(id)
            if (id == activeId) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(0xFFFFFFFF.toInt())
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(0x80FFFFFF.toInt())
            }
        }
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(allMessages) { message ->
            val intent = Intent(this, WarningActivity::class.java).apply {
                putExtra("message", message.preview)
                putExtra("sender",  message.sender)
                putExtra("result",  message.threat.name)
            }
            startActivity(intent)
        }
        findViewById<RecyclerView>(R.id.rvMessages).apply {
            layoutManager = LinearLayoutManager(this@InboxActivity)
            adapter = messageAdapter
        }
    }

    private fun applyFilters(query: String) {
        // Apply the threat filter first, then restrict those results using the search text.
        var filtered = if (currentFilter == ThreatLevel.ALL) allMessages
        else allMessages.filter { it.threat == currentFilter }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.sender.contains(query, ignoreCase = true) ||
                        it.preview.contains(query, ignoreCase = true)
            }
        }
        messageAdapter.updateItems(filtered)
    }

    override fun onResume() {
        super.onResume()
        // A detection may have happened while the user was viewing another screen.
        allMessages = MessageRepository.getInstance(this).getAllMessages()
        applyFilters(findViewById<EditText>(R.id.etSearch).text.toString())
    }
}
