package com.example.mymusicapp

import android.net.Uri

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val data: String, // Đường dẫn file nhạc
    val albumArtUri: Uri? // THÊM DÒNG NÀY để chứa link ảnh bìa
)