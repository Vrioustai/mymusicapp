package com.example.mymusicapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// Đây là file thay thế cho ZingChartFragment
class ChatMainFragment : Fragment() {

    private lateinit var recyclerContacts: RecyclerView
    private lateinit var adapter: ChatContactAdapter
    private val contactList = mutableListOf<ChatContact>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_chat_main, container, false)

        // Tạo danh sách liên hệ giả (placeholder)
        setupContactList()

        recyclerContacts = view.findViewById(R.id.recyclerChatContacts)
        adapter = ChatContactAdapter(contactList)
        recyclerContacts.adapter = adapter
        recyclerContacts.layoutManager = LinearLayoutManager(requireContext())

        return view
    }

    private fun setupContactList() {
        contactList.clear()
        contactList.add(ChatContact("Bạn bè 1", "Bạn đang nghe gì thế?", "9:24"))
        contactList.add(ChatContact("Người lạ", "Chào bạn, làm quen nhé!", "9:20"))
        contactList.add(ChatContact("Nhóm nhạc", "Tối nay đi xem show không...", "8:15"))
    }
}