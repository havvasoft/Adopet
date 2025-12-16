package com.example.adopet

import java.io.Serializable

data class PetModel(
    val name: String,
    val location: String,
    val desc: String,     // Açıklama
    val gender: String,   // Cinsiyet
    val breed: String,    // Irk
    val age: String,      // Yaş
    val imageRes: Int,    // Resim ID
    val lat: Double = 0.0,
    val lng: Double = 0.0
) : Serializable