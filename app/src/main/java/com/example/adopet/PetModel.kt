package com.example.adopet

import java.io.Serializable

data class PetModel(
    val name: String,
    val location: String,
    val desc: String,
    val gender: String,
    val breed: String,
    val age: String,
    val imageRes: Int,
    val lat: Double = 0.0,
    val lng: Double = 0.0
) : Serializable