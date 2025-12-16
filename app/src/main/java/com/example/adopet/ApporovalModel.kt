package com.example.adopet

data class ApprovalModel(
    val petName: String,
    val applicantName: String,
    val imageRes: Int,
    var status: Int
)