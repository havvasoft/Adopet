package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class FavoritesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        val rvFavorites = findViewById<RecyclerView>(R.id.rvFavorites)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        // --- GERİ BUTONU ---
        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
            finish()
        }

        // --- ALT MENÜ ---
        bottomNav.selectedItemId = R.id.nav_favorites
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                    finish()
                    true
                }
                R.id.nav_favorites -> true
                R.id.nav_ai -> {
                    startActivity(Intent(this, AiAssistantActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_inbox -> {
                    startActivity(Intent(this, InboxActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                else -> false
            }
        }

        // --- FAVORİ VERİLERİ ---
        // Not: Eğer img_pamuk vb. sende yoksa kırmızı yanar.
        // O yüzden garanti olsun diye logo veya var olan resimleri koydum.
        val favoritePets = ArrayList<PetModel>()

        favoritePets.add(PetModel("Pamuk", "Ankara", "Uysal", "Dişi", "Ankara Kedisi", "2 Yaş", R.drawable.img_pamuk, 39.99, 32.86))
        favoritePets.add(PetModel("Rocky", "İstanbul", "Enerjik", "Erkek", "Terrier", "1 Yaş", R.drawable.img_rocky, 41.16, 29.05))
        favoritePets.add(PetModel("Limon", "İzmir", "Oyuncu", "Dişi", "Tekir", "3 Aylık", R.drawable.img_limon, 38.42, 27.14))

        rvFavorites.layoutManager = LinearLayoutManager(this)
        rvFavorites.adapter = PetAdapter(favoritePets)
    }
}