package com.example.mymusicapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvGoToSignUp: TextView // THÊM DÒNG NÀY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp) // THÊM DÒNG NÀY

        btnLogin.setOnClickListener {
            performLogin()
        }
        
        // THÊM SỰ KIỆN CLICK MỚI
        tvGoToSignUp.setOnClickListener {
            // Mở màn hình SignUpActivity
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }
    }

    // CẬP NHẬT HOÀN TOÀN HÀM NÀY
    private fun performLogin() {
        val usernameInput = etUsername.text.toString()
        val passwordInput = etPassword.text.toString()

        // 1. Lấy tài khoản đã lưu
        val savedUsername = sessionManager.getSavedUsername()
        val savedPassword = sessionManager.getSavedPassword()

        // 2. Kiểm tra xem đã đăng kí chưa
        if (savedUsername == null || savedPassword == null) {
            Toast.makeText(this, "Bạn chưa đăng kí tài khoản. \nVui lòng nhấn 'Đăng kí ngay'", Toast.LENGTH_LONG).show()
            return
        }

        // 3. Kiểm tra thông tin đăng nhập
        if (usernameInput == savedUsername && passwordInput == savedPassword) {
            // Đăng nhập thành công
            sessionManager.saveLoginState(true)
            navigateToMain()
        } else {
            // Đăng nhập thất bại
            Toast.makeText(this, "Sai tên đăng nhập hoặc mật khẩu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}