package com.example.shesync

import android.content.Context.MODE_PRIVATE // *** ADDED THIS MISSING IMPORT ***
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
        durationPicker.value = 5 // Default value

        findViewById<Button>(R.id.btnNext2).setOnClickListener {
            // Save the selected value to SharedPreferences
            savePeriodDuration()

            // Navigate to the next screen
            startActivity(Intent(this, Onboarding3Activity::class.java))
        }
    }

    /**
     * A dedicated, clean function to save the data.
     */
    private fun savePeriodDuration() {
        // 1. Get the SharedPreferences object
        val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)

        // 2. Get the editor
        val editor = prefs.edit()

        // 3. Put the integer value with the correct key
        editor.putInt("selectedPeriodLength", durationPicker.value)

        // 4. Apply the changes to save them
        editor.apply()
    }
}

