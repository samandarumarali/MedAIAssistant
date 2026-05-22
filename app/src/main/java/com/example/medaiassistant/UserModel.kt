package com.example.medaiassistant

data class UserModel(
    val uid: String = "",
    val role: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val login: String = "",
    val password: String = "",
    val specialty: String = "",
    val experienceYear: String = "",
    val createdAt: Long = 0L
)