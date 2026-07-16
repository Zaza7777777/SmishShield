package com.example.replit_smish



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

/**
 * Displays the compact recent-activity list on the dashboard. Selecting any
 * row opens the inbox, where the user can see the message in more detail.
 */
class ActivityFeedAdapter(
    private var items: List<ActivityItem>,
    private val onClick: (ActivityItem) -> Unit,
) : RecyclerView.Adapter<ActivityFeedAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon:    ImageView = view.findViewById(R.id.ivThreatIcon)
        val tvSender:  TextView  = view.findViewById(R.id.tvSender)
        val tvPreview: TextView  = view.findViewById(R.id.tvPreview)
        val tvTime:    TextView  = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_activity, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvSender.text  = item.sender
        holder.tvPreview.text = item.preview
        holder.tvTime.text    = item.time

        // The icon and colour give a quick visual summary before opening the inbox.
        val iconAndTint: Pair<Int, Int> = when (item.threat) {
            ThreatLevel.DANGER -> R.drawable.ic_shield_alert to 0xFFEF4444.toInt()
            ThreatLevel.SUSPICIOUS -> R.drawable.ic_shield_alert to 0xFFF59E0B.toInt()
            else -> R.drawable.ic_shield_check to 0xFF22C55E.toInt()
        }
        val (iconRes, tint) = iconAndTint
        holder.ivIcon.setImageResource(iconRes)
        holder.ivIcon.setColorFilter(tint)

        holder.itemView.setOnClickListener { onClick(item) }
    }

    fun updateItems(newItems: List<ActivityItem>) {
        // Keep the dashboard list smooth when new detections arrive.
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(o: Int, n: Int) = items[o].sender == newItems[n].sender
            override fun areContentsTheSame(o: Int, n: Int) = items[o] == newItems[n]
        })
        items = newItems
        diff.dispatchUpdatesTo(this)
    }
}
