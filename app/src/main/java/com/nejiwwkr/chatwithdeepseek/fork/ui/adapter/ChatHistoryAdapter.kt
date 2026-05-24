package com.nejiwwkr.chatwithdeepseek.fork.ui.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory
import java.text.SimpleDateFormat
import java.util.Locale

class ChatHistoryAdapter(
    private val onItemClick: (ChatHistory) -> Unit,
    private val onItemLongClick: (ChatHistory, Boolean) -> Unit,
    private val context: Activity
) : ListAdapter<ChatHistory, ChatHistoryAdapter.ViewHolder>(
    DiffCallback()
) {

    private var selectionMode = false
    private val selectedItems = mutableSetOf<Long>()
    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleText)
        val preview: TextView = itemView.findViewById(R.id.previewText)
        val time: TextView = itemView.findViewById(R.id.timeText)
        val count: TextView = itemView.findViewById(R.id.messageCountText)
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_history, parent, false)
        return ViewHolder(
            view
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val history = getItem(position)

        holder.title.text = history.title
        holder.preview.text = history.preview
        holder.time.text = dateFormat.format(history.updatedAt)
        holder.count.text = context.resources.getQuantityString(R.plurals.dialog_count,history.messageCount,history.messageCount)

        holder.checkBox.visibility = if (selectionMode) View.VISIBLE else View.GONE
        holder.checkBox.isChecked = selectedItems.contains(history.id)

        holder.itemView.setOnClickListener {
            if (selectionMode) {
                toggleSelection(history.id)
                holder.checkBox.isChecked = selectedItems.contains(history.id)
                onItemLongClick(history, true)
            } else {
                onItemClick(history)
            }
        }

        holder.itemView.setOnLongClickListener {
            toggleSelection(history.id)
            selectionMode = true
            onItemLongClick(history, false)
            true
        }
    }

    private fun toggleSelection(id: Long) {
        val position = currentList.indexOfFirst { it.id == id }
        if (position == -1) return
        if (selectedItems.add(id) || selectedItems.remove(id)) {
            notifyItemChanged(position)
        }
    }

    fun clearSelection() {
        selectedItems.clear()
        selectionMode = false
        for (i in 0 until itemCount) {
            notifyItemChanged(i)
        }
    }

    fun getSelectedIds(): List<Long> = selectedItems.toList()

    class DiffCallback : DiffUtil.ItemCallback<ChatHistory>() {
        override fun areItemsTheSame(oldItem: ChatHistory, newItem: ChatHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ChatHistory, newItem: ChatHistory): Boolean {
            return oldItem == newItem
        }
    }
}