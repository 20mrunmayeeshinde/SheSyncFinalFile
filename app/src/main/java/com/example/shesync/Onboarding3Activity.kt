package com.example.shesync

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Onboarding3Activity : AppCompatActivity() {

    private lateinit var cyclePicker: NumberPicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding3)

        cyclePicker = findViewById(R.id.cyclePicker)
        cyclePicker.minValue = 21
        cyclePicker.maxValue = 35
        cyclePicker.value = 28

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)

            // CORRECTED: Use the .apply scope function correctly
            prefs.edit().apply {
                putInt("cycleLength", cyclePicker.value)
                putBoolean("isLoggedIn", true)
            }

            val intent = Intent(this, MainActivityWithBottomNav::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }


    }
}
