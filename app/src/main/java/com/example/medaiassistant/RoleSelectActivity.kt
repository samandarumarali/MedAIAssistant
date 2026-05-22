package com.example.medaiassistant

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class RoleSelectActivity : AppCompatActivity() {

    private lateinit var cardDoctor: LinearLayout
    private lateinit var cardUser: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_select)

        cardDoctor = findViewById(R.id.cardDoctor)
        cardUser = findViewById(R.id.cardUser)

        cardDoctor.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("selected_role", "doctor")
            startActivity(intent)
        }

        cardUser.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("selected_role", "user")
            startActivity(intent)
        }
    }
}