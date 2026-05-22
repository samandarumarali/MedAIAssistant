package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var cardMedicineScanner: LinearLayout
    private lateinit var cardAiDiagnosis: LinearLayout
    private lateinit var cardAnalysisAi: LinearLayout
    private lateinit var cardMap: LinearLayout
    private lateinit var cardEarlyDetection: LinearLayout
    private lateinit var cardXrayCt: LinearLayout
    private lateinit var cardEasternMedicine: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupClicks()
    }

    private fun bindViews() {
        cardMedicineScanner = findViewById(R.id.cardMedicineScanner)
        cardAiDiagnosis = findViewById(R.id.cardAiDiagnosis)
        cardAnalysisAi = findViewById(R.id.cardAnalysisAi)
        cardMap = findViewById(R.id.cardMap)
        cardEarlyDetection = findViewById(R.id.cardEarlyDetection)
        cardXrayCt = findViewById(R.id.cardXrayCt)
        cardEasternMedicine = findViewById(R.id.cardEasternMedicine)
    }

    private fun setupClicks() {

        cardMedicineScanner.setOnClickListener {
            startActivity(Intent(this, MedicineScannerActivity::class.java))
        }

        cardAiDiagnosis.setOnClickListener {
            showModuleMessage(
                "AI Diagnostika",
                "Bu modulda simptomlar kiritiladi va taxminiy holat bo‘yicha dastlabki AI tahlil olinadi."
            )
        }

        cardAnalysisAi.setOnClickListener {
            showModuleMessage(
                "Analiz AI",
                "Bu modulda analiz rasmi yuklanadi va natijalar oddiy tilda tushuntiriladi."
            )
        }

        cardMap.setOnClickListener {
            showModuleMessage(
                "Xarita",
                "Bu modulda yaqin dorixona, klinika va shifoxonalar ko‘rsatiladi."
            )
        }

        cardEarlyDetection.setOnClickListener {
            showModuleMessage(
                "Erta aniqlash",
                "Bu modulda harorat, qon bosimi, puls va shikoyatlar asosida xavf darajasi baholanadi."
            )
        }

        cardXrayCt.setOnClickListener {
            showModuleMessage(
                "Rentgen / KT",
                "Bu modulda rentgen yoki KT tasviri bo‘yicha dastlabki AI izoh beriladi."
            )
        }

        cardEasternMedicine.setOnClickListener {
            startActivity(Intent(this, EasternMedicineActivity::class.java))
        }
    }

    private fun showModuleMessage(title: String, message: String) {
        Toast.makeText(this, "$title: $message", Toast.LENGTH_LONG).show()
    }
}