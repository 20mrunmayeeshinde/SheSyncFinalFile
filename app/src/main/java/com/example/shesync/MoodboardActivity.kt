package com.example.shesync

import android.content.Context.MODE_PRIVATE
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class MoodBoardActivity : AppCompatActivity() {

    private lateinit var ivBackMood: ImageView
    private lateinit var moodGrid: GridLayout

    private val moods = listOf(
        "😊" to "Happy",
        "😢" to "Sad",
        "😴" to "Tired",
        "😠" to "Angry",
        "😰" to "Anxious",
        "🤗" to "Loved",
        "😌" to "Calm",
        "🤒" to "Sick",
        "💪" to "Energetic"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_moodboard)

        ivBackMood = findViewById(R.id.ivBackMood)
        moodGrid = findViewById(R.id.moodGrid)

        setupMoodGrid()

        ivBackMood.setOnClickListener {
            finish()
        }
    }

    private fun setupMoodGrid() {
        // Set the column count to 3 for a 3x3 grid
        moodGrid.columnCount = 3

        for ((emoji, moodName) in moods) {
            val moodLayout = createMoodItem(emoji, moodName)
            moodGrid.addView(moodLayout)
        }
    }

    private fun createMoodItem(emoji: String, name: String): TextView {
        val textView = TextView(this)
        textView.text = "$emoji\n$name"
        textView.gravity = Gravity.CENTER
        textView.setPadding(8, 16, 8, 16)
        textView.setTextColor(Color.DKGRAY)
        textView.textSize = 20f // Larger text for better UI
        textView.setBackgroundResource(R.drawable.bg_rounded_white)
        textView.elevation = 8f // Adds a subtle shadow

        val params = GridLayout.LayoutParams()
        params.width = 0
        params.height = 0
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.setMargins(16, 16, 16, 16)
        textView.layoutParams = params

        textView.setOnClickListener {
            Toast.makeText(this, "You're feeling $name today", Toast.LENGTH_SHORT).show()

            val prefs = getSharedPreferences("SheSync", MODE_PRIVATE)
            prefs.edit {
                putString("todayMood", name)
                putLong("moodTimestamp", System.currentTimeMillis())
            }
            finish()
        }
        return textView
    }
}