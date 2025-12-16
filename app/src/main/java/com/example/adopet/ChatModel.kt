package com.example.adopet

data class ChatModel(
    val userName: String,      // Kullanıcı veya İlan Adı (Örn: Ayşe Yılmaz)
    val lastMessage: String,   // Son Mesaj
    val time: String,          // Saat
    val userImage: Int,        // Profil Resmi (R.drawable...)
    var isNew: Boolean         // Okunmadı mı? (true ise kalın yazı ve nokta olur)
)