package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var tvLoginTitle: TextView
    private lateinit var tvLoginSubtitle: TextView
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    private val db = FirebaseFirestore.getInstance()
    private val prefsName = "medai_session"

    private var selectedRole: String = "user"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        selectedRole = intent.getStringExtra("selected_role") ?: "user"

        bindViews()
        setupTextByRole()
        setupClicks()
    }

    private fun bindViews() {
        tvLoginTitle = findViewById(R.id.tvLoginTitle)
        tvLoginSubtitle = findViewById(R.id.tvLoginSubtitle)
        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)
    }

    private fun setupTextByRole() {
        if (selectedRole == "doctor") {
            tvLoginTitle.text = "Vrach kabinetiga kirish"
            tvLoginSubtitle.text = "Vrach sifatida login va parolingizni kiriting"
        } else {
            tvLoginTitle.text = "Foydalanuvchi kabinetiga kirish"
            tvLoginSubtitle.text = "Oddiy foydalanuvchi sifatida login va parolingizni kiriting"
        }
    }

    private fun setupClicks() {
        btnLogin.setOnClickListener {
            loginUser()
        }

        tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            intent.putExtra("selected_role", selectedRole)
            startActivity(intent)
        }
    }

    private fun loginUser() {
        val login = etLogin.text.toString().trim().lowercase()
        val password = etPassword.text.toString().trim()

        if (login.isEmpty()) {
            etLogin.error = "Login kiriting"
            etLogin.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Parol kiriting"
            etPassword.requestFocus()
            return
        }

        btnLogin.isEnabled = false
        btnLogin.text = "Tekshirilmoqda..."

        db.collection("users")
            .whereEqualTo("login", login)
            .whereEqualTo("password", password)
            .get()
            .addOnSuccessListener { result ->
                btnLogin.isEnabled = true
                btnLogin.text = "Kirish"

                if (result.isEmpty) {
                    Toast.makeText(
                        this,
                        "Login yoki parol noto‘g‘ri",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnSuccessListener
                }

                val document = result.documents[0]

                val uid = document.getString("uid") ?: document.id
                val role = document.getString("role") ?: ""
                val firstName = document.getString("firstName") ?: ""
                val lastName = document.getString("lastName") ?: ""
                val loginFromDb = document.getString("login") ?: login
                val specialty = document.getString("specialty") ?: ""
                val experienceYear = document.getString("experienceYear") ?: ""

                if (role != "doctor" && role != "user") {
                    Toast.makeText(
                        this,
                        "Role noto‘g‘ri saqlangan. Firestore’da role doctor yoki user bo‘lishi kerak.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnSuccessListener
                }

                saveSession(
                    uid = uid,
                    role = role,
                    firstName = firstName,
                    lastName = lastName,
                    login = loginFromDb,
                    specialty = specialty,
                    experienceYear = experienceYear
                )

                if (role == "doctor") {
                    val intent = Intent(this, DoctorHomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }
            .addOnFailureListener { e ->
                btnLogin.isEnabled = true
                btnLogin.text = "Kirish"

                Toast.makeText(
                    this,
                    "Firebase xatolik: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun saveSession(
        uid: String,
        role: String,
        firstName: String,
        lastName: String,
        login: String,
        specialty: String,
        experienceYear: String
    ) {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)

        prefs.edit()
            .putBoolean("isLoggedIn", true)
            .putString("uid", uid)
            .putString("role", role)
            .putString("firstName", firstName)
            .putString("lastName", lastName)
            .putString("login", login)
            .putString("specialty", specialty)
            .putString("experienceYear", experienceYear)
            .apply()
    }
}