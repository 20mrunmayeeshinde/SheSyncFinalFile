package com.example.shesync

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class Onboarding1Activity : AppCompatActivity() {

    private lateinit var monthPicker: NumberPicker
    private lateinit var dayPicker: NumberPicker
    private lateinit var yearPicker: NumberPicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding1)

        monthPicker = findViewById(R.id.monthPicker)
        dayPicker = findViewById(R.id.dayPicker)
        yearPicker = findViewById(R.id.yearPicker)

        setupPickers()

        findViewById<Button>(R.id.btnNext1).setOnClickListener {
            saveData()
            startActivity(Intent(this, Onboarding2Activity::class.java))
        }
    }

    private fun setupPickers() {
        val calendar = Calendar.getInstance()
        // ... (existing month and year setup code) ...

        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        monthPicker.displayedValues = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        yearPicker.minValue = calendar.get(Calendar.YEAR) - 5
        yearPicker.maxValue = calendar.get(Calendar.YEAR)

        // Function to update the days
        fun updateDays() {
            val selectedYear = yearPicker.value
            val selectedMonth = monthPicker.value

            val tempCal = Calendar.getInstance()
            // Calendar month is 0-indexed, so subtract 1
            tempCal.set(selectedYear, selectedMonth - 1, 1)
            val maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            dayPicker.maxValue = maxDays
        }

        // Add listeners to update the day picker
        monthPicker.setOnValueChangedListener { _, _, _ -> updateDays() }
        yearPicker.setOnValueChangedListener { _, _, _ -> updateDays() }

        // Set initial values
        yearPicker.value = calendar.get(Calendar.YEAR)
        monthPicker.value = calendar.get(Calendar.MONTH) + 1
        updateDays() // Set the correct max days for the initial month
        dayPicker.value = calendar.get(Calendar.DAY_OF_MONTH)
    }
    private fun saveData() {
        val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)
        prefs.edit().apply {
            putInt("lastPeriodMonth", monthPicker.value)
            putInt("lastPeriodDay", dayPicker.value)
            putInt("lastPeriodYear", yearPicker.value)

        }
    }
}
