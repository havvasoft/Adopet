package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // 3 saniye (3000 ms) bekle ve LoginActivity'ye geç
        Handler(Looper.getMainLooper()).postDelayed({

            // LoginActivity'yi başlat
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // EN ÖNEMLİ SATIR: Splash ekranını öldür!
            // Bunu yapmazsak geri tuşuna basınca veya uygulama açılırken hafızada kalır
            finish()

        }, 3000)
    }
}