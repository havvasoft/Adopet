package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class AdminDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Artık XML dosyasını oluşturduğumuz için bu satır hata vermeyecek
        setContentView(R.layout.activity_admin_dashboard)

        // 1. Ürün/İlan Yönetimi -> İlan Ekleme Sayfasına Gider
        findViewById<CardView>(R.id.cardProducts).setOnClickListener {
            // Eskiden AddListingActivity'ye gidiyordu, şimdi Yönetim listesine gidecek
            val intent = Intent(this, AdminListingManagementActivity::class.java)
            startActivity(intent)
        }

        // 2. Kullanıcı Yönetimi
        // 2. Kullanıcı Yönetimi
        findViewById<CardView>(R.id.cardUsers).setOnClickListener {
            val intent = Intent(this, AdminUserListActivity::class.java)
            startActivity(intent)
        }

        // 3. Siparişler / Başvurular
        findViewById<CardView>(R.id.cardOrders).setOnClickListener {
            val intent = Intent(this, AdminApprovalsActivity::class.java)
            startActivity(intent)
        }

        // 4. Admin Profili
        findViewById<CardView>(R.id.cardAdminProfile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        // Çıkış Yap (Sağ üstteki buton)
        findViewById<ImageView>(R.id.btnAdminLogout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            // Geri tuşuna basınca panele dönemesin diye tüm geçmişi siliyoruz
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}