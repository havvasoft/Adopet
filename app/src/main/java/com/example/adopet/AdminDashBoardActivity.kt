package com.example.adopet

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class AdminDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        findViewById<CardView>(R.id.cardProducts).setOnClickListener {
            val intent = Intent(this, AdminListingManagementActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.cardUsers).setOnClickListener {
            val intent = Intent(this, AdminUserListActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.cardOrders).setOnClickListener {
            val intent = Intent(this, AdminApprovalsActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.cardAdminProfile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.btnAdminLogout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}