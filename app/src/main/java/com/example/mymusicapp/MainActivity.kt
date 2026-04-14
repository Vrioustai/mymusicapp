package com.example.mymusicapp

import android.content.ContentUris
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    
    // BIẾN MỚI: Quản lý hàng đợi (Queue)
    private var currentSong: Song? = null
    private var currentPlaylist: List<Song> = listOf() // Danh sách đang phát
    private var currentSongIndex: Int = -1 // Vị trí bài hát đang phát
    
    // Views
    private lateinit var miniPlayerContainer: ConstraintLayout
    private lateinit var tvMiniTitle: TextView
    private lateinit var tvMiniArtist: TextView
    private lateinit var btnMiniPlayPause: ImageButton
    private lateinit var btnMiniNext: ImageButton // MỚI
    private lateinit var btnMiniPrev: ImageButton // MỚI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)
        
        miniPlayerContainer = findViewById(R.id.miniPlayerContainer)
        tvMiniTitle = findViewById(R.id.tvMiniTitle)
        tvMiniArtist = findViewById(R.id.tvMiniArtist)
        btnMiniPlayPause = findViewById(R.id.btnMiniPlayPause)
        btnMiniNext = findViewById(R.id.btnMiniNext) // MỚI
        btnMiniPrev = findViewById(R.id.btnMiniPrev) // MỚI

        if (savedInstanceState == null) {
            loadFragment(KhapPhaFragment())
            bottomNav.selectedItemId = R.id.nav_kham_pha 
        }

        // Điều hướng Bottom Nav
        bottomNav.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            when (item.itemId) {
                R.id.nav_kham_pha -> selectedFragment = KhapPhaFragment()
                R.id.nav_thu_vien -> selectedFragment = LibraryFragment() // Đã cập nhật
                R.id.nav_zingchart -> selectedFragment = ChatMainFragment()
                R.id.nav_phong_nhac -> selectedFragment = PhongNhacFragment()
                R.id.nav_ca_nhan -> selectedFragment = CaNhanFragment() // Đã cập nhật
            }
            selectedFragment?.let { loadFragment(it) }
            true
        }
        
        // Sự kiện click cho các nút mini-player
        btnMiniPlayPause.setOnClickListener { togglePlayPause() }
        btnMiniNext.setOnClickListener { playNext() } // MỚI
        btnMiniPrev.setOnClickListener { playPrevious() } // MỚI
    }

    // CẬP NHẬT HÀM NÀY: Giờ nó nhận cả danh sách và vị trí
    fun onSongSelected(song: Song, playlist: List<Song>, position: Int) {
        currentSong = song
        currentPlaylist = playlist // Lưu lại danh sách đang phát
        currentSongIndex = position // Lưu lại vị trí

        playSong(song.data)
        
        tvMiniTitle.text = song.title
        tvMiniArtist.text = song.artist
        btnMiniPlayPause.setImageResource(R.drawable.ic_pause)
        miniPlayerContainer.visibility = View.VISIBLE
    }

    private fun playSong(filePath: String) {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(filePath)
                prepare()
                start()
                
                // CẬP NHẬT: Tự động chuyển bài khi hết
                setOnCompletionListener {
                    playNext()
                }
                
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity, "Lỗi khi phát nhạc", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun togglePlayPause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                btnMiniPlayPause.setImageResource(R.drawable.ic_play)
            } else {
                it.start()
                btnMiniPlayPause.setImageResource(R.drawable.ic_pause)
            }
        }
    }

    // HÀM MỚI: Chuyển bài kế tiếp
    private fun playNext() {
        if (currentPlaylist.isEmpty()) return

        // Tăng vị trí
        currentSongIndex++

        // Nếu hết danh sách, quay lại bài đầu tiên
        if (currentSongIndex >= currentPlaylist.size) {
            currentSongIndex = 0
        }

        // Lấy bài hát mới và phát
        val nextSong = currentPlaylist[currentSongIndex]
        onSongSelected(nextSong, currentPlaylist, currentSongIndex)
    }

    // HÀM MỚI: Chuyển về bài trước
    private fun playPrevious() {
        if (currentPlaylist.isEmpty()) return

        // Giảm vị trí
        currentSongIndex--

        // Nếu đang ở bài đầu, quay về bài cuối
        if (currentSongIndex < 0) {
            currentSongIndex = currentPlaylist.size - 1
        }

        // Lấy bài hát mới và phát
        val prevSong = currentPlaylist[currentSongIndex]
        onSongSelected(prevSong, currentPlaylist, currentSongIndex)
    }

    // Hàm loadFragment (Dùng cho Bottom Nav)
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    // Hàm navigateTo (Dùng cho các nhánh nhỏ)
    fun navigateTo(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null) 
            .commit()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}