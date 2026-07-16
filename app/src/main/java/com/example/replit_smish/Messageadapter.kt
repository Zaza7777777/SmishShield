package com.example.replit_smish



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

/**
 * Connects stored message results to the inbox RecyclerView. Each row changes
 * its badge, icon, and colour depending on the message threat level.
 */
class MessageAdapter(
    private var items: List<MessageItem>,
    private val onClick: (MessageItem) -> Unit,
) : RecyclerView.Adapter<MessageAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val dangerBar:   View       = view.findViewById(R.id.dangerBar)
        val tvInitial:   TextView   = view.findViewById(R.id.tvInitial)
        val statusBadge: FrameLayout = view.findViewById(R.id.statusBadge)
        val ivBadgeIcon: ImageView  = view.findViewById(R.id.ivBadgeIcon)
        val tvName:      TextView   = view.findViewById(R.id.tvName)
        val tvTime:      TextView   = view.findViewById(R.id.tvTime)
        val tvPreview:   TextView   = view.findViewById(R.id.tvPreview)
        val tvThreatType:TextView   = view.findViewById(R.id.tvThreatType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val msg = items[position]

        holder.tvInitial.text  = msg.initial
        holder.tvName.text     = msg.name
        holder.tvTime.text     = msg.time
        holder.tvPreview.text  = msg.preview

        // Recycled rows must have every visual state set here, otherwise an old
        // warning style could incorrectly appear on a safe message.
        when (msg.threat) {
            ThreatLevel.DANGER -> {
                holder.dangerBar.visibility = View.VISIBLE
                holder.tvInitial.setBackgroundResource(R.drawable.bg_avatar_danger)
                holder.tvInitial.setTextColor(0xFFEF4444.toInt())
                holder.statusBadge.setBackgroundResource(R.drawable.bg_status_badge_danger)
                holder.ivBadgeIcon.setImageResource(R.drawable.ic_shield_alert)
                holder.tvThreatType.visibility = View.VISIBLE
                holder.tvThreatType.text = msg.threatType.uppercase()
                holder.tvThreatType.setBackgroundResource(R.drawable.bg_threat_badge_danger)
                holder.tvThreatType.setTextColor(0xFFEF4444.toInt())
                holder.itemView.setBackgroundColor(0x0AEF4444.toInt())
            }
            ThreatLevel.SUSPICIOUS -> {
                holder.dangerBar.visibility = View.GONE
                holder.tvInitial.setBackgroundResource(R.drawable.bg_avatar_suspicious)
                holder.tvInitial.setTextColor(0xFFF59E0B.toInt())
                holder.statusBadge.setBackgroundResource(R.drawable.bg_status_badge_suspicious)
                holder.ivBadgeIcon.setImageResource(R.drawable.ic_shield_alert)
                if (msg.threatType.isNotEmpty()) {
                    holder.tvThreatType.visibility = View.VISIBLE
                    holder.tvThreatType.text = msg.threatType.uppercase()
                    holder.tvThreatType.setBackgroundResource(R.drawable.bg_threat_badge_suspicious)
                    holder.tvThreatType.setTextColor(0xFFF59E0B.toInt())
                } else {
                    holder.tvThreatType.visibility = View.GONE
                }
                holder.itemView.setBackgroundColor(0x00000000)
            }
            else -> {
                holder.dangerBar.visibility = View.GONE
                holder.tvInitial.setBackgroundResource(R.drawable.bg_avatar_safe)
                holder.tvInitial.setTextColor(0x99FFFFFF.toInt())
                holder.statusBadge.setBackgroundResource(R.drawable.bg_status_badge_safe)
                holder.ivBadgeIcon.setImageResource(R.drawable.ic_shield_check)
                holder.tvThreatType.visibility = View.GONE
                holder.itemView.setBackgroundColor(0x00000000)
            }
        }

        holder.itemView.setOnClickListener { onClick(msg) }
    }

    fun updateItems(newItems: List<MessageItem>) {
        // DiffUtil redraws only rows that changed instead of refreshing the full list.
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(o: Int, n: Int) = items[o].id == newItems[n].id
            override fun areContentsTheSame(o: Int, n: Int) = items[o] == newItems[n]
        })
        items = newItems
        diff.dispatchUpdatesTo(this)
    }
}
