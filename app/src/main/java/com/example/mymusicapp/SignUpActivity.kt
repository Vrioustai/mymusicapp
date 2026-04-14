package com.example.mymusicapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var etNewUsername: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnSignUp: Button
    private lateinit var tvGoToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        sessionManager = SessionManager(this)

        etNewUsername = findViewById(R.id.etNewUsername)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnSignUp = findViewById(R.id.btnSignUp)
        tvGoToLogin = findViewById(R.id.tvGoToLogin)

        btnSignUp.setOnClickListener {
            performSignUp()
        }

        tvGoToLogin.setOnClickListener {
            // Quay lại màn hình Login
            finish()
        }
    }

    private fun performSignUp() {
        val username = etNewUsername.text.toString()
        val password = etNewPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        // 1. Kiểm tra các ô
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền tất cả thông tin", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Kiểm tra mật khẩu khớp
        if (password != confirmPassword) {
            etConfirmPassword.error = "Mật khẩu không khớp"
            return
        }

        // 3. (Kiểm tra xem tài khoản đã tồn tại chưa)
        if (sessionManager.getSavedUsername() != null) {
            Toast.makeText(this, "Ứng dụng này chỉ hỗ trợ 1 tài khoản. \nVui lòng đăng xuất ở máy khác.", Toast.LENGTH_LONG).show()
            return
        }

        // 4. Lưu tài khoản mới
        sessionManager.saveUserDetails(username, password)
        Toast.makeText(this, "Đăng kí thành công!", Toast.LENGTH_SHORT).show()

        // 5. Quay lại màn hình Login
        finish()
    }
}