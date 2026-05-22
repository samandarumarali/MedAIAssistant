package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class DoctorPassportActivity : AppCompatActivity() {

    private lateinit var etDoctorFullName: EditText
    private lateinit var etPosition: EditText
    private lateinit var etSpecialty: EditText
    private lateinit var etWorkplace: EditText
    private lateinit var etExperience: EditText
    private lateinit var etPhone: EditText
    private lateinit var etCertificateNumber: EditText
    private lateinit var etReceptionTime: EditText
    private lateinit var etAbout: EditText
    private lateinit var btnConfirmPassport: Button

    private val db = FirebaseFirestore.getInstance()
    private val prefsName = "medai_session"

    // Bu yerga keyin Netlify yoki Firebase Hosting linkingizni yozasiz
    private val publicSiteBaseUrl = "https://tangerine-semifreddo-2c5e37.netlify.app"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_passport)

        bindViews()
        setupClicks()
    }

    private fun bindViews() {
        etDoctorFullName = findViewById(R.id.etDoctorFullName)
        etPosition = findViewById(R.id.etPosition)
        etSpecialty = findViewById(R.id.etSpecialty)
        etWorkplace = findViewById(R.id.etWorkplace)
        etExperience = findViewById(R.id.etExperience)
        etPhone = findViewById(R.id.etPhone)
        etCertificateNumber = findViewById(R.id.etCertificateNumber)
        etReceptionTime = findViewById(R.id.etReceptionTime)
        etAbout = findViewById(R.id.etAbout)
        btnConfirmPassport = findViewById(R.id.btnConfirmPassport)
    }

    private fun setupClicks() {
        btnConfirmPassport.setOnClickListener {
            saveDoctorProfile()
        }
    }

    private fun saveDoctorProfile() {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)

        val uidFromSession = prefs.getString("uid", "") ?: ""
        val uid = if (uidFromSession.isNotEmpty()) {
            uidFromSession
        } else {
            db.collection("doctor_profiles").document().id
        }

        val fullName = etDoctorFullName.text.toString().trim()
        val position = etPosition.text.toString().trim()
        val specialty = etSpecialty.text.toString().trim()
        val workplace = etWorkplace.text.toString().trim()
        val experience = etExperience.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val certificateNumber = etCertificateNumber.text.toString().trim()
        val receptionTime = etReceptionTime.text.toString().trim()
        val about = etAbout.text.toString().trim()

        if (fullName.isEmpty()) {
            etDoctorFullName.error = "F.I.Sh. kiriting"
            etDoctorFullName.requestFocus()
            return
        }

        if (position.isEmpty()) {
            etPosition.error = "Lavozim kiriting"
            etPosition.requestFocus()
            return
        }

        if (specialty.isEmpty()) {
            etSpecialty.error = "Mutaxassislik kiriting"
            etSpecialty.requestFocus()
            return
        }

        if (workplace.isEmpty()) {
            etWorkplace.error = "Ish joyini kiriting"
            etWorkplace.requestFocus()
            return
        }

        if (phone.isEmpty()) {
            etPhone.error = "Telefon raqamini kiriting"
            etPhone.requestFocus()
            return
        }

        val profileUrl = "$publicSiteBaseUrl/doctor/$uid"

        val doctorProfile = hashMapOf(
            "uid" to uid,
            "fullName" to fullName,
            "position" to position,
            "specialty" to specialty,
            "workplace" to workplace,
            "experience" to experience,
            "phone" to phone,
            "certificateNumber" to certificateNumber,
            "receptionTime" to receptionTime,
            "about" to about,
            "status" to "Tasdiqlangan",
            "rating" to 4.8,
            "profileUrl" to profileUrl,
            "createdAt" to System.currentTimeMillis()
        )

        btnConfirmPassport.isEnabled = false
        btnConfirmPassport.text = "Saqlanmoqda..."

        db.collection("doctor_profiles")
            .document(uid)
            .set(doctorProfile)
            .addOnSuccessListener {
                btnConfirmPassport.isEnabled = true
                btnConfirmPassport.text = "Tasdiqlash va QR yaratish"

                Toast.makeText(this, "Shifokor web profili yaratildi", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, DoctorQrActivity::class.java)
                intent.putExtra("doctor_uid", uid)
                intent.putExtra("profile_url", profileUrl)
                startActivity(intent)
            }
            .addOnFailureListener { e ->
                btnConfirmPassport.isEnabled = true
                btnConfirmPassport.text = "Tasdiqlash va QR yaratish"

                Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}