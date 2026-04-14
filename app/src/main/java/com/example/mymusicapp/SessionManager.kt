package com.example.mymusicapp

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences
    private val editor: SharedPreferences.Editor

    private val PREF_NAME = "MyMusicAppSession"
    private val KEY_IS_LOGGED_IN = "isLoggedIn"
    private val KEY_USERNAME = "username"
    private val KEY_PASSWORD = "password"
    
    // MỚI: Key cho Thùng rác
    // Chúng ta sẽ lưu một Set (tập hợp) các ID bài hát đã bị xóa
    private val KEY_TRASHED_SONG_IDS = "trashedSongIds"

    init {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        editor = prefs.edit()
    }

    // (Các hàm đăng nhập/đăng xuất giữ nguyên)
    fun saveLoginState(isLoggedIn: Boolean) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun saveUserDetails(username: String, password: String) {
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_PASSWORD, password)
        editor.apply()
    }

    fun getSavedUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }
    
    fun getSavedPassword(): String? {
        return prefs.getString(KEY_PASSWORD, null)
    }

    fun logout() {
        // CẬP NHẬT: Khi đăng xuất, cũng xóa thùng rác
        // (Bạn có thể thay đổi logic này nếu muốn giữ thùng rác)
        editor.clear()
        editor.apply()
    }

    // ----- CÁC HÀM MỚI CHO THÙNG RÁC -----

    /**
     * Lấy danh sách ID các bài hát trong thùng rác
     */
    fun getTrashedSongIds(): Set<String> {
        // Trả về một Set<String> các ID
        return prefs.getStringSet(KEY_TRASHED_SONG_IDS, emptySet()) ?: emptySet()
    }

    /**
     * Thêm một bài hát vào thùng rác
     */
    fun trashSong(songId: Long) {
        val trashedIds = getTrashedSongIds().toMutableSet()
        trashedIds.add(songId.toString()) // Thêm ID mới
        editor.putStringSet(KEY_TRASHED_SONG_IDS, trashedIds)
        editor.apply()
    }

    /**
     * Khôi phục một bài hát từ thùng rác
     */
    fun restoreSong(songId: Long) {
        val trashedIds = getTrashedSongIds().toMutableSet()
        trashedIds.remove(songId.toString()) // Xóa ID khỏi danh sách
        editor.putStringSet(KEY_TRASHED_SONG_IDS, trashedIds)
        editor.apply()
    }

    /**
     * Kiểm tra xem một bài hát có đang ở trong thùng rác không
     */
    fun isSongTrashed(songId: Long): Boolean {
        return getTrashedSongIds().contains(songId.toString())
    }
}