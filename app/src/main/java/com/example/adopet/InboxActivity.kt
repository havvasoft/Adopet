package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class InboxActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inbox)

        val rvInbox = findViewById<RecyclerView>(R.id.rvInbox)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        val btnBack = findViewById<ImageButton>(R.id.btnBackInbox)

        // --- GERİ BUTONU (KAYMA ANİMASYONLU) ---
        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
            finish()
        }

        // --- 1. MESAJ VERİLERİ (10 Adet Gerçekçi Konuşma) ---
        val chatList = ArrayList<ChatModel>()

        // Not: Sondaki 'true' okunmamış mesaj (koyu renk), 'false' okunmuş mesaj anlamına geliyor.

        chatList.add(ChatModel("Ayşe Yılmaz", "Merhaba, Limon için yazmıştım. Hâlâ sahiplendirilmeyi bekliyor mu?", "10:30", R.drawable.img_limon, true))
        chatList.add(ChatModel("Mehmet Demir", "Aşı karnesi mevcut mu? Evde bir kedim daha var, anlaşabilirler mi?", "09:15", R.drawable.img_golge, true))
        chatList.add(ChatModel("Zeynep Kaya", "İlanı şimdi gördüm, çok tatlı! Sahiplenme şartlarınız nelerdir?", "Dün", R.drawable.img_mia, false))
        chatList.add(ChatModel("Ali Vural", "Hafta sonu müsait misiniz? Kafesiyle birlikte mi vereceksiniz?", "Dün", R.drawable.img_bicir, false))
        chatList.add(ChatModel("Elif Çelik", "Konumunuz tam olarak neresi? Akşam iş çıkışı uğrayabilirim.", "Pzt", R.drawable.img_pati, false))
        chatList.add(ChatModel("Burak Öz", "Daha önce köpek besledim, tecrübeliyim. Bahçeli evim var.", "Pzt", R.drawable.img_karabas, false))
        chatList.add(ChatModel("Selin Ak", "Merhaba, ilandaki fotoğraflar güncel mi? Yeni fotoğraf atabilir misiniz?", "Paz", R.drawable.img_sans, false))
        chatList.add(ChatModel("Caner Erkin", "Mama olarak ne kullanıyorsunuz? Ona göre hazırlıklı gelelim.", "Paz", R.drawable.img_zeytin, false))
        chatList.add(ChatModel("Gamze Yurt", "Kalıcı yuva bulunana kadar geçici yuva (foster) olabilirim.", "Cmt", R.drawable.img_duman, false))
        chatList.add(ChatModel("Mert Koç", "Telefon numaranızı alabilir miyim? Detayları konuşsak daha iyi olur.", "Cmt", R.drawable.img_coco, false))

        // Adapter Bağlantısı
        rvInbox.layoutManager = LinearLayoutManager(this)
        rvInbox.adapter = InboxAdapter(chatList) // Buradaki Adapter ismin neyse o kalmalı (ChatAdapter veya InboxAdapter)

        // --- ALT MENÜ AYARLARI ---
        bottomNav.selectedItemId = R.id.nav_inbox
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                    finish()
                    true
                }
                R.id.nav_favorites -> {
                    startActivity(Intent(this, FavoritesActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_ai -> {
                    startActivity(Intent(this, AiAssistantActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_inbox -> true
                else -> false
            }
        }
    }
}