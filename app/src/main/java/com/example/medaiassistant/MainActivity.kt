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
    private lateinit var cardDoctorPassport: LinearLayout
    private lateinit var cardPregnancy: LinearLayout
    private lateinit var cardBaby: LinearLayout
    private lateinit var cardHistory: LinearLayout
    private lateinit var cardProfile: LinearLayout
    private lateinit var cardHelp: LinearLayout
    private lateinit var btnNotification: TextView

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
        cardDoctorPassport = findViewById(R.id.cardDoctorPassport)
        cardPregnancy = findViewById(R.id.cardPregnancy)
        cardBaby = findViewById(R.id.cardBaby)
        cardHistory = findViewById(R.id.cardHistory)
        cardProfile = findViewById(R.id.cardProfile)
        cardHelp = findViewById(R.id.cardHelp)
        btnNotification = findViewById(R.id.btnNotification)
    }

    private fun setupClicks() {
        cardMedicineScanner.setOnClickListener {
            showModuleMessage("Dori Scanner", "Bu modulda dori rasmi, nomi yoki QR-kodi orqali dori haqida ma’lumot tekshiriladi.")
        }

        cardAiDiagnosis.setOnClickListener {
            showModuleMessage("AI Diagnostika", "Bu modulda simptomlar kiritiladi va taxminiy holat bo‘yicha dastlabki AI tahlil olinadi.")
        }

        cardAnalysisAi.setOnClickListener {
            showModuleMessage("Analiz AI", "Bu modulda analiz rasmi yuklanadi va natijalar oddiy tilda tushuntiriladi.")
        }

        cardMap.setOnClickListener {
            showModuleMessage("Xarita", "Bu modulda yaqin dorixona, klinika va shifoxonalar ko‘rsatiladi.")
        }

        cardEarlyDetection.setOnClickListener {
            showModuleMessage("Erta aniqlash", "Bu modulda harorat, qon bosimi, puls va shikoyatlar asosida xavf darajasi baholanadi.")
        }

        cardXrayCt.setOnClickListener {
            showModuleMessage("Rentgen / KT", "Bu modulda rentgen yoki KT tasviri bo‘yicha dastlabki AI izoh beriladi.")
        }

        cardDoctorPassport.setOnClickListener {
            showModuleMessage("Raqamli pasport", "Bu modulda tibbiyot xodimining raqamli profili va QR-kodli pasporti yaratiladi.")
        }

        cardPregnancy.setOnClickListener {
            showModuleMessage("Homiladorlik monitoringi", "Bu modulda homilador ayol ko‘rsatkichlari kiritilib, xavf darajasi baholanadi.")
        }

        cardBaby.setOnClickListener {
            showModuleMessage("Chaqaloq monitoringi", "Bu modulda chaqaloqning vazni, harorati, emish holati va umumiy ahvoli kuzatiladi.")
        }

        cardHistory.setOnClickListener {
            showModuleMessage("Tarix", "Bu bo‘limda oldingi tekshiruvlar, analizlar va monitoring natijalari saqlanadi.")
        }

        cardProfile.setOnClickListener {
            showModuleMessage("Profil", "Bu bo‘limda foydalanuvchi ma’lumotlari va sozlamalar joylashadi.")
        }

        cardHelp.setOnClickListener {
            showModuleMessage("Yordam", "Bu bo‘limda ilovadan foydalanish bo‘yicha yo‘riqnoma bo‘ladi.")
        }

        btnNotification.setOnClickListener {
            Toast.makeText(this, "Hozircha yangi bildirishnoma yo‘q", Toast.LENGTH_SHORT).show()
        }

        cardMedicineScanner.setOnClickListener {
            startActivity(Intent(this, MedicineScannerActivity::class.java))
        }
    }

    private fun showModuleMessage(title: String, message: String) {
        Toast.makeText(this, "$title: $message", Toast.LENGTH_LONG).show()
    }
}