package com.example.shesync

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity

class Onboarding2Activity : AppCompatActivity() {

    private lateinit var durationPicker: NumberPicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding2)

        durationPicker = findViewById(R.id.durationPicker)
        durationPicker.minValue = 1
        durationPicker.maxValue = 10
        durationPicker.value = 5

        findViewById<Button>(R.id.btnNext2).setOnClickListener {
            val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)
            prefs.edit().putInt("periodDuration", durationPicker.value).apply()

            startActivity(Intent(this, Onboarding3Activity::class.java))
        }
    }
}