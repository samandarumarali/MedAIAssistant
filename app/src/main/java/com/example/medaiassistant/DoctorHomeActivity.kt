package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class DoctorHomeActivity : AppCompatActivity() {

    private lateinit var tvDoctorName: TextView
    private lateinit var tvDoctorEmail: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvExperience: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvWorkplace: TextView
    private lateinit var btnDoctorPassport: Button
    private lateinit var btnLogout: Button

    private val db = FirebaseFirestore.getInstance()
    private val prefsName = "medai_session"

    private var currentUid: String = ""
    private var currentRole: String = ""
    private var firstName: String = ""
    private var lastName: String = ""
    private var specialty: String = ""
    private var experienceYear: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_home)

        bindViews()
        loadSession()
        setupClicks()
    }

    override fun onResume() {
        super.onResume()
        if (currentUid.isNotEmpty() && currentRole == "doctor") {
            loadDoctorProfile()
        }
    }

    private fun bindViews() {
        tvDoctorName = findViewById(R.id.tvDoctorName)
        tvDoctorEmail = findViewById(R.id.tvDoctorEmail)
        tvStatus = findViewById(R.id.tvStatus)
        tvExperience = findViewById(R.id.tvExperience)
        tvRating = findViewById(R.id.tvRating)
        tvWorkplace = findViewById(R.id.tvWorkplace)
        btnDoctorPassport = findViewById(R.id.btnDoctorPassport)
        btnLogout = findViewById(R.id.btnLogout)
    }

    private fun loadSession() {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)

        currentUid = prefs.getString("uid", "") ?: ""
        currentRole = prefs.getString("role", "") ?: ""
        firstName = prefs.getString("firstName", "") ?: ""
        lastName = prefs.getString("lastName", "") ?: ""
        specialty = prefs.getString("specialty", "") ?: ""
        experienceYear = prefs.getString("experienceYear", "") ?: ""

        if (currentUid.isEmpty()) {
            Toast.makeText(this, "Session topilmadi", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, RoleSelectActivity::class.java))
            finish()
            return
        }

        if (currentRole != "doctor") {
            Toast.makeText(this, "Bu bo‘lim faqat vrachlar uchun", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        tvDoctorName.text = "Dr. $firstName $lastName"
        tvDoctorEmail.text = if (specialty.isNotEmpty()) specialty else "Vrach kabineti"
        tvStatus.text = "Tekshiruvda"
        tvExperience.text = if (experienceYear.isNotEmpty()) experienceYear else "-"
        tvRating.text = "4.8"
        tvWorkplace.text = "-"

        loadDoctorProfile()
    }

    private fun loadDoctorProfile() {
        db.collection("doctor_profiles")
            .document(currentUid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val fullName = document.getString("fullName") ?: "$firstName $lastName"
                    val position = document.getString("position") ?: "Vrach"
                    val docSpecialty = document.getString("specialty") ?: specialty
                    val workplace = document.getString("workplace") ?: "-"
                    val experience = document.getString("experience") ?: experienceYear
                    val status = document.getString("status") ?: "Tekshiruvda"
                    val rating = document.getDouble("rating") ?: 4.8

                    tvDoctorName.text = "Dr. $fullName"
                    tvDoctorEmail.text = "$position • $docSpecialty"
                    tvWorkplace.text = workplace
                    tvExperience.text = if (experience.isNotEmpty()) experience else "-"
                    tvStatus.text = status
                    tvRating.text = rating.toString()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ma’lumot yuklanmadi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupClicks() {
        btnDoctorPassport.setOnClickListener {
            startActivity(Intent(this, DoctorPassportActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
            prefs.edit().clear().apply()

            val intent = Intent(this, RoleSelectActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}