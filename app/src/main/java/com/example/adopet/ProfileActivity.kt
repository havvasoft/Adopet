package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView

    // Galeriden fotoğraf seçme aracı
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            // Seçilen resmi ekrana koy
            imgProfile.setImageURI(uri)
            Toast.makeText(this, "Profil fotoğrafı güncellendi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Elemanları Bul
        imgProfile = findViewById(R.id.imgProfile)
        val imgEditPhoto = findViewById<ImageView>(R.id.imgEditPhoto) // Kamera ikonu

        val etName = findViewById<EditText>(R.id.etProfileName)
        val etEmail = findViewById<EditText>(R.id.etProfileEmail)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)
        val btnDeactivate = findViewById<Button>(R.id.btnDeactivateAccount)
        val btnResetPass = findViewById<Button>(R.id.btnResetPassword)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        // --- FOTOĞRAF DEĞİŞTİRME ---
        // Hem resme hem de kamera ikonuna tıklayınca galeri açılsın
        imgProfile.setOnClickListener { pickImageLauncher.launch("image/*") }
        imgEditPhoto.setOnClickListener { pickImageLauncher.launch("image/*") }

        // --- GERİ BUTONU ---
        btnBack.setOnClickListener { finish() }

        // --- KAYDET BUTONU ---
        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val email = etEmail.text.toString()

            if(name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Lütfen boş alan bırakmayın.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Profil başarıyla güncellendi: $name", Toast.LENGTH_SHORT).show()
                finish() // İşlem bitince sayfayı kapatabiliriz veya kalabiliriz
            }
        }

        // --- ŞİFRE SIFIRLAMA ---
        btnResetPass.setOnClickListener {
            val email = etEmail.text.toString()
            Toast.makeText(this, "$email adresine şifre sıfırlama linki yollandı.", Toast.LENGTH_LONG).show()
        }

        // --- HESABI PASİFLEŞTİRME ---
        btnDeactivate.setOnClickListener {
            Toast.makeText(this, "Hesabınız pasifleştirildi. Çıkış yapılıyor...", Toast.LENGTH_LONG).show()

            val intent = Intent(this, LoginActivity::class.java)
            // Geri dönemesin diye geçmişi siliyoruz
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}