package com.example.medaiassistant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class DoctorQrActivity : AppCompatActivity() {

    private lateinit var tvDoctorName: TextView
    private lateinit var tvDoctorSpecialty: TextView
    private lateinit var tvDoctorPhone: TextView
    private lateinit var tvDoctorLink: TextView
    private lateinit var imgDoctorQr: ImageView
    private lateinit var btnCopyLink: Button

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_qr)

        bindViews()

        val doctorUid = intent.getStringExtra("doctor_uid")
        val profileUrl = intent.getStringExtra("profile_url")

        if (doctorUid.isNullOrEmpty()) {
            Toast.makeText(this, "Doctor UID topilmadi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadDoctorProfile(doctorUid, profileUrl)
    }

    private fun bindViews() {
        tvDoctorName = findViewById(R.id.tvDoctorName)
        tvDoctorSpecialty = findViewById(R.id.tvDoctorSpecialty)
        tvDoctorPhone = findViewById(R.id.tvDoctorPhone)
        tvDoctorLink = findViewById(R.id.tvDoctorLink)
        imgDoctorQr = findViewById(R.id.imgDoctorQr)
        btnCopyLink = findViewById(R.id.btnCopyLink)
    }

    private fun loadDoctorProfile(uid: String, passedProfileUrl: String?) {
        db.collection("doctor_profiles")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    Toast.makeText(this, "Vrach profili topilmadi", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val fullName = doc.getString("fullName") ?: "Shifokor"
                val specialty = doc.getString("specialty") ?: "-"
                val phone = doc.getString("phone") ?: "-"
                val profileUrl = passedProfileUrl ?: doc.getString("profileUrl") ?: ""

                tvDoctorName.text = fullName
                tvDoctorSpecialty.text = specialty
                tvDoctorPhone.text = "Telefon: $phone"
                tvDoctorLink.text = profileUrl

                imgDoctorQr.setImageBitmap(generateQrCode(profileUrl))

                btnCopyLink.setOnClickListener {
                    copyText(profileUrl)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun generateQrCode(text: String): Bitmap {
        val size = 560
        val bits = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, if (bits[x, y]) Color.BLACK else Color.WHITE)
            }
        }

        return bitmap
    }

    private fun copyText(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Doctor profile link", text))
        Toast.makeText(this, "Silka nusxalandi", Toast.LENGTH_SHORT).show()
    }
}