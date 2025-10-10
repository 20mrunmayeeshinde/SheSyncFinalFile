package com.example.shesync

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class OnboardingActivity : AppCompatActivity() {

    private lateinit var btnLetsStart: MaterialButton
    private lateinit var btnRestoreData: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        // Hide action bar
        supportActionBar?.hide()

        // Initialize buttons
        btnLetsStart = findViewById(R.id.btnLetsStart)
        btnRestoreData = findViewById(R.id.btnRestoreData)

        // Set click listeners
        btnLetsStart.setOnClickListener {
            // Navigate to Signup Activity
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        btnRestoreData.setOnClickListener {
            // Navigate to Login Activity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}