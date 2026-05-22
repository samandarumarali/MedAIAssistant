package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var tvRegisterTitle: TextView
    private lateinit var tvRegisterSubtitle: TextView
    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var layoutDoctorExtra: LinearLayout
    private lateinit var etSpecialty: EditText
    private lateinit var etExperienceYear: EditText
    private lateinit var btnRegister: Button

    private val db = FirebaseFirestore.getInstance()
    private val prefsName = "medai_session"

    private var selectedRole: String = "user"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        selectedRole = intent.getStringExtra("selected_role") ?: "user"

        bindViews()
        setupByRole()
        setupClicks()
    }

    private fun bindViews() {
        tvRegisterTitle = findViewById(R.id.tvRegisterTitle)
        tvRegisterSubtitle = findViewById(R.id.tvRegisterSubtitle)
        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        layoutDoctorExtra = findViewById(R.id.layoutDoctorExtra)
        etSpecialty = findViewById(R.id.etSpecialty)
        etExperienceYear = findViewById(R.id.etExperienceYear)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun setupByRole() {
        if (selectedRole == "doctor") {
            tvRegisterTitle.text = "Vrach ro‘yxatdan o‘tishi"
            tvRegisterSubtitle.text = "Shifokor profilingiz uchun ma’lumotlarni kiriting"
            layoutDoctorExtra.visibility = View.VISIBLE
        } else {
            tvRegisterTitle.text = "Foydalanuvchi ro‘yxatdan o‘tishi"
            tvRegisterSubtitle.text = "Oddiy foydalanuvchi sifatida hisob yarating"
            layoutDoctorExtra.visibility = View.GONE
        }
    }

    private fun setupClicks() {
        btnRegister.setOnClickListener {
            checkLoginAndRegister()
        }
    }

    private fun checkLoginAndRegister() {
        val login = etLogin.text.toString().trim().lowercase()

        if (login.isEmpty()) {
            etLogin.error = "Login kiriting"
            etLogin.requestFocus()
            return
        }

        if (login.length < 3) {
            etLogin.error = "Login kamida 3 ta belgidan iborat bo‘lsin"
            etLogin.requestFocus()
            return
        }

        btnRegister.isEnabled = false
        btnRegister.text = "Login tekshirilmoqda..."

        db.collection("users")
            .whereEqualTo("login", login)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    btnRegister.isEnabled = true
                    btnRegister.text = "Ro‘yxatdan o‘tish"

                    Toast.makeText(
                        this,
                        "Bu login band. Boshqa login kiriting.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    registerUser()
                }
            }
            .addOnFailureListener { e ->
                btnRegister.isEnabled = true
                btnRegister.text = "Ro‘yxatdan o‘tish"

                Toast.makeText(
                    this,
                    "Login tekshirishda xatolik: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun registerUser() {
        val firstName = etFirstName.text.toString().trim()
        val lastName = etLastName.text.toString().trim()
        val login = etLogin.text.toString().trim().lowercase()
        val password = etPassword.text.toString().trim()
        val specialty = etSpecialty.text.toString().trim()
        val experienceYear = etExperienceYear.text.toString().trim()

        if (firstName.isEmpty()) {
            etFirstName.error = "Ism kiriting"
            etFirstName.requestFocus()
            resetButton()
            return
        }

        if (lastName.isEmpty()) {
            etLastName.error = "Familiya kiriting"
            etLastName.requestFocus()
            resetButton()
            return
        }

        if (password.length < 4) {
            etPassword.error = "Parol kamida 4 ta belgi bo‘lsin"
            etPassword.requestFocus()
            resetButton()
            return
        }

        if (selectedRole == "doctor") {
            if (specialty.isEmpty()) {
                etSpecialty.error = "Mutaxassislik kiriting"
                etSpecialty.requestFocus()
                resetButton()
                return
            }

            if (experienceYear.isEmpty()) {
                etExperienceYear.error = "Tajriba yilini kiriting"
                etExperienceYear.requestFocus()
                resetButton()
                return
            }
        }

        btnRegister.isEnabled = false
        btnRegister.text = "Saqlanmoqda..."

        val docRef = db.collection("users").document()
        val uid = docRef.id

        val user = UserModel(
            uid = uid,
            role = selectedRole,
            firstName = firstName,
            lastName = lastName,
            login = login,
            password = password,
            specialty = specialty,
            experienceYear = experienceYear,
            createdAt = System.currentTimeMillis()
        )

        docRef.set(user)
            .addOnSuccessListener {
                resetButton()

                saveSession(
                    uid = uid,
                    role = selectedRole,
                    firstName = firstName,
                    lastName = lastName
                )

                Toast.makeText(
                    this,
                    "Ro‘yxatdan o‘tish muvaffaqiyatli. Login: $login",
                    Toast.LENGTH_LONG
                ).show()

                if (selectedRole == "doctor") {
                    startActivity(Intent(this, DoctorHomeActivity::class.java))
                } else {
                    startActivity(Intent(this, MainActivity::class.java))
                }

                finish()
            }
            .addOnFailureListener { e ->
                resetButton()

                Toast.makeText(
                    this,
                    "Saqlashda xatolik: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun resetButton() {
        btnRegister.isEnabled = true
        btnRegister.text = "Ro‘yxatdan o‘tish"
    }

    private fun saveSession(
        uid: String,
        role: String,
        firstName: String,
        lastName: String
    ) {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)

        prefs.edit()
            .putBoolean("isLoggedIn", true)
            .putString("uid", uid)
            .putString("role", role)
            .putString("firstName", firstName)
            .putString("lastName", lastName)
            .apply()
    }
}