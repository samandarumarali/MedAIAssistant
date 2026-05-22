package com.example.medaiassistant

data class DoctorPassportModel(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val position: String = "",
    val specialty: String = "",
    val workplace: String = "",
    val experience: String = "",
    val phone: String = "",
    val certificateNumber: String = "",
    val receptionTime: String = "",
    val about: String = "",
    val profileImageUrl: String = "",
    val certificateImageUrl: String = "",
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val status: String = "Tekshiruvda",
    val passportCode: String = "",
    val updatedAt: Long = 0L
)