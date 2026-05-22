package com.example.medaiassistant

import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class DoctorPublicProfileActivity : AppCompatActivity() {

    private lateinit var tvPublicName: TextView
    private lateinit var tvPublicSpecialty: TextView
    private lateinit var tvPublicWorkplace: TextView
    private lateinit var tvPublicExperience: TextView
    private lateinit var tvPublicPhone: TextView
    private lateinit var tvPublicReception: TextView
    private lateinit var tvPublicAbout: TextView
    private lateinit var tvPublicStatus: TextView

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_public_profile)

        bindViews()

        val doctorUid = getUidFromDeepLink(intent?.data)

        if (doctorUid.isNullOrEmpty()) {
            Toast.makeText(this, "Doctor UID topilmadi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadDoctorProfile(doctorUid)
    }

    private fun bindViews() {
        tvPublicName = findViewById(R.id.tvPublicName)
        tvPublicSpecialty = findViewById(R.id.tvPublicSpecialty)
        tvPublicWorkplace = findViewById(R.id.tvPublicWorkplace)
        tvPublicExperience = findViewById(R.id.tvPublicExperience)
        tvPublicPhone = findViewById(R.id.tvPublicPhone)
        tvPublicReception = findViewById(R.id.tvPublicReception)
        tvPublicAbout = findViewById(R.id.tvPublicAbout)
        tvPublicStatus = findViewById(R.id.tvPublicStatus)
    }

    private fun getUidFromDeepLink(uri: Uri?): String? {
        if (uri == null) return null

        if (uri.scheme == "medai" && uri.host == "doctor_profile") {
            return uri.lastPathSegment
        }

        return null
    }

    private fun loadDoctorProfile(uid: String) {
        db.collection("doctor_profiles")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    Toast.makeText(this, "Vrach profili topilmadi", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val fullName = doc.getString("fullName") ?: "-"
                val position = doc.getString("position") ?: "-"
                val specialty = doc.getString("specialty") ?: "-"
                val workplace = doc.getString("workplace") ?: "-"
                val experience = doc.getString("experience") ?: "-"
                val phone = doc.getString("phone") ?: "-"
                val receptionTime = doc.getString("receptionTime") ?: "-"
                val about = doc.getString("about") ?: "-"
                val status = doc.getString("status") ?: "Tasdiqlangan"

                tvPublicName.text = fullName
                tvPublicSpecialty.text = "$position • $specialty"
                tvPublicWorkplace.text = "Ish joyi: $workplace"
                tvPublicExperience.text = "Tajriba: $experience"
                tvPublicPhone.text = "Telefon: $phone"
                tvPublicReception.text = "Qabul vaqti: $receptionTime"
                tvPublicAbout.text = about
                tvPublicStatus.text = "Holati: $status"
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}