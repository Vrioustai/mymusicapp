package com.example.mymusicapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CaNhanFragment : Fragment() {

    private lateinit var recyclerOptions: RecyclerView
    private lateinit var adapter: ProfileOptionAdapter
    private val optionsList = mutableListOf<ProfileOption>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_ca_nhan, container, false)

        setupOptionsList() // Cập nhật danh sách

        recyclerOptions = view.findViewById(R.id.recyclerProfileOptions)
        
        adapter = ProfileOptionAdapter(optionsList) { option ->
            handleOptionClick(option)
        }
        
        recyclerOptions.adapter = adapter
        recyclerOptions.layoutManager = LinearLayoutManager(requireContext())

        return view
    }

    // CẬP NHẬT: Chỉ xử lý Cài đặt và Đăng xuất
    private fun handleOptionClick(option: ProfileOption) {
        when (option.title) {
            "Cài đặt" -> {
                Toast.makeText(requireContext(), "Mở Cài đặt", Toast.LENGTH_SHORT).show()
            }
            "Đăng xuất" -> {
                performLogout()
            }
        }
    }

    private fun performLogout() {
        val sessionManager = SessionManager(requireContext())
        sessionManager.logout()
        val intent = Intent(activity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    // CẬP NHẬT: Chỉ còn 2 tùy chọn
    private fun setupOptionsList() {
        optionsList.clear()
        optionsList.add(ProfileOption(R.drawable.ic_home, "Cài đặt"))
        optionsList.add(ProfileOption(R.drawable.ic_person, "Đăng xuất"))
    }
}