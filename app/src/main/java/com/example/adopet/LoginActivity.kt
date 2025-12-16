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

        // 1. GİRİŞ BUTONUNA TIKLAYINCA
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()

            // BURADA ARTIK YENİ FONKSİYONUMUZU KULLANIYORUZ
            if (email == "admin@adopet.com") {
                // Admin Paneline Animasyonlu Geçiş
                startActivityWithAnimation(AdminDashboardActivity::class.java)
                finish()
            } else {
                // Kullanıcı Ana Sayfaya Animasyonlu Geçiş
                startActivityWithAnimation(MainActivity::class.java)
                finish()
            }
        }

        // 2. KAYIT OL LİNKİNE TIKLAYINCA
        tvGoToRegister.setOnClickListener {
            // Kayıt Ekranına Animasyonlu Geçiş
            startActivityWithAnimation(RegisterActivity::class.java)
        }

        // 3. ŞİFREMİ UNUTTUM
        tvForgotPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Lütfen önce E-mail adresinizi girin.", Toast.LENGTH_SHORT).show()
            } else {
                // ŞİMDİLİK SADECE MESAJ GÖSTERİYORUZ (Hata vermemesi için)
                Toast.makeText(this, "Şifre sıfırlama bağlantısı $email adresine gönderildi! (Demo)", Toast.LENGTH_LONG).show()


            }
        }
    }
}