package com.example.medaiassistant

data class MedicineInfo(
    val name: String = "",
    val type: String = "",
    val manufacturer: String = "",
    val keywords: List<String> = emptyList(),
    val useInfo: String = "",
    val sideEffects: String = "",
    val warning: String = "",
    val originalPercent: Int = 0,
    val fakePercent: Int = 0
)