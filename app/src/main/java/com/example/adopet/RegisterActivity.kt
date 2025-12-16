package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etName = findViewById<EditText>(R.id.etName)
        val etSurname = findViewById<EditText>(R.id.etSurname)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPass = findViewById<EditText>(R.id.etRegPass)
        val etPassConfirm = findViewById<EditText>(R.id.etRegPassConfirm)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnGoogle = findViewById<Button>(R.id.btnGoogle)

        btnRegister.setOnClickListener {
            val isim = etName.text.toString()
            val soyisim = etSurname.text.toString()
            val sifre = etPass.text.toString()
            val sifreOnay = etPassConfirm.text.toString()

            if (isim.isEmpty() || soyisim.isEmpty() || etEmail.text.toString().isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
            }
            else if (sifre.isEmpty()) {
                Toast.makeText(this, "Lütfen şifre belirleyin!", Toast.LENGTH_SHORT).show()
            }
            else if (sifre != sifreOnay) {
                Toast.makeText(this, "Şifreler uyuşmuyor!", Toast.LENGTH_SHORT).show()
            }
            else {
                Toast.makeText(this, "Kayıt Başarılı! Hoş Geldin $isim 🎉", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Google ile giriş yakında eklenecek...", Toast.LENGTH_SHORT).show()
        }
    }
    /*override fun onBackPressed() {

        super.onBackPressed()

        finishWithAnimation()
    }*/
}