package com.example.adopet

data class ApprovalModel(
    val petName: String,     // Hangi hayvan?
    val applicantName: String, // Kim istiyor?
    val imageRes: Int,       // Hayvanın resmi
    var status: Int          // 0: Bekliyor, 1: Onaylandı, 2: Reddedildi
)