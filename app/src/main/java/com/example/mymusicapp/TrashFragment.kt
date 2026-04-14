package com.example.mymusicapp

import android.app.AlertDialog
import android.content.ContentUris
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TrashFragment : Fragment() {

    private lateinit var recyclerViewSongs: RecyclerView
    private lateinit var songAdapter: SongAdapter
    private val trashList = mutableListOf<Song>()
    private lateinit var sessionManager: SessionManager
    private lateinit var tvEmptyTrash: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_trash, container, false)
        
        sessionManager = SessionManager(requireContext())
        recyclerViewSongs = view.findViewById(R.id.recyclerViewSongList)
        tvEmptyTrash = view.findViewById(R.id.tvEmptyTrash)

        // Thiết lập Adapter
        songAdapter = SongAdapter(
            songs = trashList,
            // 1. Click 1 lần: KHÔNG LÀM GÌ (hoặc phát nhạc)
            onItemClick = { song, _ ->
                (activity as? MainActivity)?.onSongSelected(song, trashList, 0)
            },
            // 2. Click giữ: HIỂN THỊ KHÔI PHỤC
            onItemLongClick = { song ->
                showRestoreDialog(song)
            }
        )
        
        recyclerViewSongs.adapter = songAdapter
        recyclerViewSongs.layoutManager = LinearLayoutManager(requireContext())

        // Tải các bài hát trong thùng rác
        loadTrashedSongs()

        return view
    }

    private fun loadTrashedSongs() {
        trashList.clear()
        val trashedIds = sessionManager.getTrashedSongIds()

        if (trashedIds.isEmpty()) {
            tvEmptyTrash.visibility = View.VISIBLE
            recyclerViewSongs.visibility = View.GONE
            songAdapter.notifyDataSetChanged() // Xóa list cũ
            return
        }
        
        tvEmptyTrash.visibility = View.GONE
        recyclerViewSongs.visibility = View.VISIBLE

        // Lọc MediaStore để chỉ lấy các bài hát trong danh sách ID
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.DATA, MediaStore.Audio.Media.ALBUM_ID)
        
        // Tạo câu lệnh "WHERE _ID IN (id1, id2, id3, ...)"
        val selection = MediaStore.Audio.Media._ID + " IN (" + trashedIds.joinToString(",") + ")"

        val cursor = requireActivity().contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            null
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn)
                val artist = it.getString(artistColumn)
                val data = it.getString(dataColumn)
                val albumId = it.getLong(albumIdColumn)
                val albumArtUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId)
                trashList.add(Song(id, title, artist, data, albumArtUri))
            }
        }
        
        songAdapter.notifyDataSetChanged()
    }

    // Hộp thoại để khôi phục
    private fun showRestoreDialog(song: Song) {
        AlertDialog.Builder(requireContext())
            .setTitle("Khôi phục bài hát")
            .setMessage("Bạn có muốn khôi phục bài hát '${song.title}' không?")
            .setPositiveButton("Khôi phục") { _, _ ->
                sessionManager.restoreSong(song.id)
                Toast.makeText(requireContext(), "Đã khôi phục", Toast.LENGTH_SHORT).show()
                // Tải lại danh sách thùng rác (bài hát sẽ biến mất)
                loadTrashedSongs()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}