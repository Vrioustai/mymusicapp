package com.example.mymusicapp

// Dùng @DrawableRes để đảm bảo chúng ta chỉ truyền ID của icon
import androidx.annotation.DrawableRes

data class ProfileOption(
    @DrawableRes val icon: Int,
    val title: String
)