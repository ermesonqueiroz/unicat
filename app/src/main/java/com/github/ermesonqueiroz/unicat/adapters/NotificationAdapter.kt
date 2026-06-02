package com.github.ermesonqueiroz.unicat.adapters

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.Notification
import com.google.android.material.card.MaterialCardView

class NotificationAdapter(
    private var notifications: List<Notification>,
    private val onNotificationClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    fun updateList(newList: List<Notification>) {
        notifications = newList
        notifyDataSetChanged()
    }

    class NotificationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardNotification)
        val tvIcon: TextView = view.findViewById(R.id.tvNotificationIcon)
        val tvMessage: TextView = view.findViewById(R.id.tvNotificationMessage)
        val tvTime: TextView = view.findViewById(R.id.tvNotificationTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]

        holder.tvIcon.text = notification.icon
        holder.tvMessage.text = notification.message
        
        val timeAgo = if (notification.timestamp != null) {
            DateUtils.getRelativeTimeSpanString(
                notification.timestamp.toDate().time,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            ).toString()
        } else {
            "Agora"
        }
        holder.tvTime.text = timeAgo

        if (!notification.read) {
            holder.card.setCardBackgroundColor(holder.itemView.context.getColor(R.color.mod_success_bg))
            holder.card.setStrokeColor(holder.itemView.context.getColor(R.color.md_theme_primary))
        } else {
            holder.card.setCardBackgroundColor(holder.itemView.context.getColor(R.color.white))
            holder.card.setStrokeColor(holder.itemView.context.getColor(R.color.md_theme_outlineVariant))
        }

        holder.itemView.setOnClickListener { onNotificationClick(notification) }
    }

    override fun getItemCount(): Int = notifications.size
}