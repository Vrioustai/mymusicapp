package com.example.mymusicapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class LibraryFragment : Fragment() {

    private lateinit var recyclerOptions: RecyclerView
    private lateinit var adapter: ProfileOptionAdapter
    private val optionsList = mutableListOf<ProfileOption>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_library, container, false)
        setupOptionsList()
        recyclerOptions = view.findViewById(R.id.recyclerLibraryOptions)
        
        adapter = ProfileOptionAdapter(optionsList) { option ->
            handleOptionClick(option)
        }
        
        recyclerOptions.adapter = adapter
        recyclerOptions.layoutManager = LinearLayoutManager(requireContext())
        return view
    }

    // CẬP NHẬT: Thêm logic click cho "Thùng rác"
    private fun handleOptionClick(option: ProfileOption) {
        val mainActivity = activity as? MainActivity ?: return

        when (option.title) {
            "Playlist cá nhân" -> {
                mainActivity.navigateTo(PlaylistFragment())
            }
            "Nhạc Offline" -> {
                mainActivity.navigateTo(OfflineMusicFragment())
            }
            "Yêu thích" -> {
                mainActivity.navigateTo(FavoritesFragment())
            }
            "Toàn bộ bài hát" -> {
                Toast.makeText(requireContext(), "Mở toàn bộ bài hát", Toast.LENGTH_SHORT).show()
            }
            // MỚI: Xử lý click Thùng rác
            "Thùng rác" -> {
                mainActivity.navigateTo(TrashFragment())
            }
        }
    }

    // CẬP NHẬT: Thêm "Thùng rác" vào danh sách
    private fun setupOptionsList() {
        optionsList.clear()
        optionsList.add(ProfileOption(R.drawable.ic_library_music, "Playlist cá nhân"))
        optionsList.add(ProfileOption(R.drawable.ic_music_note, "Nhạc Offline"))
        optionsList.add(ProfileOption(R.drawable.ic_bar_chart, "Yêu thích"))
        optionsList.add(ProfileOption(R.drawable.ic_home, "Toàn bộ bài hát"))
        optionsList.add(ProfileOption(R.drawable.ic_person, "Thùng rác")) // (Nên dùng icon thùng rác)
    }
}