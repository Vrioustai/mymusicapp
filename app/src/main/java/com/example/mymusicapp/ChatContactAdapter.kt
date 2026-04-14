package com.example.mymusicapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatContactAdapter(
    private val contacts: List<ChatContact>
) : RecyclerView.Adapter<ChatContactAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvContactName)
        val lastMessage: TextView = itemView.findViewById(R.id.tvLastMessage)
        val timestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_chat_contact, parent, false)
        return ChatViewHolder(view)
    }

    override fun getItemCount(): Int = contacts.size

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val contact = contacts[position]
        holder.name.text = contact.name
        holder.lastMessage.text = contact.lastMessage
        holder.timestamp.text = contact.timestamp
    }
}