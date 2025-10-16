package com.example.shesync

import android.content.Context.MODE_PRIVATE // Ensure this import is present
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity

class Onboarding3Activity : AppCompatActivity() {

    private lateinit var cyclePicker: NumberPicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding3)

        cyclePicker = findViewById(R.id.cyclePicker)
        cyclePicker.minValue = 21
        cyclePicker.maxValue = 35
        cyclePicker.value = 28 // Default value

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            // Save the final piece of data
            saveCycleLength()

            // Navigate to the main app, clearing the onboarding history
            val intent = Intent(this, MainActivityWithBottomNav::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    /**
     *  *** THIS FUNCTION IS NOW FIXED ***
     *  It saves the cycle length and the login status correctly.
     */
    private fun saveCycleLength() {
        val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)
        val editor = prefs.edit()

        // Put the cycle length with the correct key
        editor.putInt("selectedCycleLength", cyclePicker.value)

        // Mark that the user has completed onboarding/login
        editor.putBoolean("isLoggedIn", true)

        // Apply the changes to save them to the device
        editor.apply()
    }
}

