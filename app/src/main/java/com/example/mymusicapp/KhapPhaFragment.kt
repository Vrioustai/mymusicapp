package com.example.mymusicapp

import android.Manifest
import android.app.AlertDialog
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class KhapPhaFragment : Fragment(), SearchView.OnQueryTextListener {
    private val fullSongList = mutableListOf<Song>()
    private val displaySongList = mutableListOf<Song>()
    private lateinit var recyclerGoiY: RecyclerView
    private lateinit var songAdapter: SongAdapter
    private lateinit var searchView: SearchView
    private lateinit var sessionManager: SessionManager

    private lateinit var imgBanner: ImageView

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                loadSongs()
            } else {
                Toast.makeText(requireContext(), "Cần cấp quyền", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_khap_pha, container, false)
        sessionManager = SessionManager(requireContext())
        
        imgBanner = view.findViewById(R.id.imgBanner)
        recyclerGoiY = view.findViewById(R.id.recyclerGoiY)
        searchView = view.findViewById(R.id.searchView)
        
        Glide.with(this)
            .load(R.drawable.banner_main)
            .into(imgBanner)

        songAdapter = SongAdapter(
            songs = displaySongList,
            onItemClick = { song, _ ->
                val originalIndex = fullSongList.indexOf(song)
                (activity as? MainActivity)?.onSongSelected(song, fullSongList, originalIndex)
            },
            onItemLongClick = { song ->
                showTrashDialog(song)
            }
        )
        
        recyclerGoiY.adapter = songAdapter
        recyclerGoiY.layoutManager = LinearLayoutManager(requireContext())
        searchView.setOnQueryTextListener(this)
        
        recyclerGoiY.isNestedScrollingEnabled = false

        return view
    }

    override fun onResume() {
        super.onResume()
        checkPermissionAndLoadSongs()
    }

    private fun showTrashDialog(song: Song) {
        AlertDialog.Builder(requireContext())
            .setTitle("Chuyển vào thùng rác")
            .setMessage("Bạn có muốn xóa tạm bài hát '${song.title}' không?")
            .setPositiveButton("Xóa tạm") { _, _ ->
                sessionManager.trashSong(song.id)
                Toast.makeText(requireContext(), "Đã chuyển vào thùng rác", Toast.LENGTH_SHORT).show()
                loadSongs()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun checkPermissionAndLoadSongs() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        when {
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> loadSongs()
            else -> requestPermissionLauncher.launch(permission)
        }
    }

    private fun loadSongs() {
        fullSongList.clear()
        val trashedIds = sessionManager.getTrashedSongIds()
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.DATA, MediaStore.Audio.Media.ALBUM_ID)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val cursor = requireActivity().contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, selection, null, null)
        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                if (trashedIds.contains(id.toString())) {
                    continue
                }
                val title = it.getString(titleColumn)
                val artist = it.getString(artistColumn)
                val data = it.getString(dataColumn)
                val albumId = it.getLong(albumIdColumn)
                val albumArtUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId)
                fullSongList.add(Song(id, title, artist, data, albumArtUri))
            }
        } 
        filterList(searchView.query.toString())
    }

    override fun onQueryTextSubmit(query: String?): Boolean {
        filterList(query)
        return true
    }
    override fun onQueryTextChange(newText: String?): Boolean {
        filterList(newText)
        return true
    }
    private fun filterList(query: String?) {
        displaySongList.clear()
        if (query.isNullOrEmpty()) {
            displaySongList.addAll(fullSongList)
        } else {
            val filterPattern = query.toString().lowercase().trim()
            for (song in fullSongList) {
                if (song.title.lowercase().contains(filterPattern) || 
                    song.artist.lowercase().contains(filterPattern)) {
                    displaySongList.add(song)
                }
            }
        }
        songAdapter.notifyDataSetChanged()
    }
}