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
        findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters(s?.toString() ?: "")
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupFilterChips() {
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
        allMessages = MessageRepository.getInstance(this).getAllMessages()
        applyFilters(findViewById<EditText>(R.id.etSearch).text.toString())
    }
}