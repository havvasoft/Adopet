package com.example.adopet

data class ChatMessage(
    val message: String,
    val isSentByMe: Boolean // true: Ben (Sağ), false: O (Sol)
)