package com.example.adopet

// Bu sınıf sadece veri taşımak için var
data class MessageModel(
    val name: String,       // Barınak Adı
    val lastMessage: String,// Son mesaj içeriği
    val time: String,       // Saat (14:30)
    val imageResId: Int     // Profil resmi (R.drawable.logo gibi)
)