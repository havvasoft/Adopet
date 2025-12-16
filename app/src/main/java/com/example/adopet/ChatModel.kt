package com.example.adopet

data class ChatModel(
    val userName: String,
    val lastMessage: String,
    val time: String,
    val userImage: Int,
    var isNew: Boolean
)