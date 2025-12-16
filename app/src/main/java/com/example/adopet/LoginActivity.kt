package com.example.adopet

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class LoginActivity : AppCompatActivity() {



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)



        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tvGoToRegister = findViewById<TextView>(R.id.tvGoToRegister)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()

            if (email == "admin@adopet.com") {
                startActivityWithAnimation(AdminDashboardActivity::class.java)
                finish()
            } else {
                startActivityWithAnimation(MainActivity::class.java)
                finish()
            }
        }

        tvGoToRegister.setOnClickListener {
            startActivityWithAnimation(RegisterActivity::class.java)
        }

        tvForgotPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Lütfen önce E-mail adresinizi girin.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Şifre sıfırlama bağlantısı $email adresine gönderildi! (Demo)", Toast.LENGTH_LONG).show()


            }
        }
    }
}