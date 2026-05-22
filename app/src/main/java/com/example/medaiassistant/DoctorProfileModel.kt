package com.example.medaiassistant

data class DoctorProfileModel(
    val uid: String = "",
    val fullName: String = "",
    val position: String = "",
    val specialty: String = "",
    val workplace: String = "",
    val experience: String = "",
    val phone: String = "",
    val certificateNumber: String = "",
    val receptionTime: String = "",
    val about: String = "",
    val status: String = "Tasdiqlangan",
    val profileLink: String = "",
    val createdAt: Long = 0L
)