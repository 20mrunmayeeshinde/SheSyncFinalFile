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
            // This function now correctly saves the combined date
            saveData()
            startActivity(Intent(this, Onboarding2Activity::class.java))
        }
    }

    private fun setupPickers() {
        val calendar = Calendar.getInstance()

        // Month Picker
        val months = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        monthPicker.displayedValues = months
        monthPicker.value = calendar.get(Calendar.MONTH) + 1 // Set current month

        // Year Picker
        yearPicker.minValue = calendar.get(Calendar.YEAR) - 5
        yearPicker.maxValue = calendar.get(Calendar.YEAR)
        yearPicker.value = calendar.get(Calendar.YEAR) // Set current year

        // Day Picker (will be updated by listeners)
        dayPicker.minValue = 1
        dayPicker.maxValue = 31 // Set a default max

        // Listener to update the number of days when month or year changes
        val listener = NumberPicker.OnValueChangeListener { _, _, _ ->
            val selectedYear = yearPicker.value
            val selectedMonth = monthPicker.value

            // Use a calendar to find the max days for the selected month/year
            val tempCal = Calendar.getInstance()
            // Calendar month is 0-indexed, so we subtract 1
            tempCal.set(selectedYear, selectedMonth - 1, 1)
            val maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

            // Prevent dayPicker from having an invalid value
            if (dayPicker.value > maxDays) {
                dayPicker.value = maxDays
            }
            dayPicker.maxValue = maxDays
        }

        monthPicker.setOnValueChangedListener(listener)
        yearPicker.setOnValueChangedListener(listener)

        // Set initial values and trigger the listener to set the correct max days
        monthPicker.value = calendar.get(Calendar.MONTH) + 1
        yearPicker.value = calendar.get(Calendar.YEAR)
        listener.onValueChange(dayPicker, 0, 0) // Manually trigger listener
        dayPicker.value = calendar.get(Calendar.DAY_OF_MONTH)
    }

    /**
     *  *** THIS FUNCTION IS NOW FIXED ***
     *  It now calculates the date in milliseconds and saves it with the correct key.
     */
    private fun saveData() {
        // 1. Get the selected values from the pickers.
        val selectedYear = yearPicker.value
        val selectedMonth = monthPicker.value - 1 // Calendar months are 0-indexed (0=Jan, 1=Feb, etc.)
        val selectedDay = dayPicker.value

        // 2. Create a Calendar object with the selected date.
        val selectedDateCalendar = Calendar.getInstance().apply {
            set(selectedYear, selectedMonth, selectedDay)
            // It's good practice to clear the time part to avoid timezone issues
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // 3. Get the date as a single Long value (milliseconds).
        val selectedDateInMillis = selectedDateCalendar.timeInMillis

        // 4. Save this single Long value to SharedPreferences.
        val prefs = getSharedPreferences("SheSync", MODE_PRIVATE).edit()
        prefs.putLong("lastPeriodStartDate", selectedDateInMillis)
        prefs.apply() // Save the changes!
    }
}
