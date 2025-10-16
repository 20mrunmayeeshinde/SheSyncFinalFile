package com.example.shesync

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class DashboardFragment : Fragment() {

    // --- Views ---
    private lateinit var btnMoodTracker: MaterialButton
    private lateinit var tvPeriodDay: TextView
    private lateinit var tvDateRange: TextView
    private lateinit var tvNextPeriod: TextView
    private lateinit var tvAvgPeriod: TextView
    private lateinit var tvAvgCycle: TextView
    private lateinit var tvHistoryDate: TextView

    // --- ActivityResultLaunchers ---
    private val moodBoardResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val selectedMood = data?.getStringExtra("SELECTED_MOOD")

            if (!selectedMood.isNullOrEmpty()) {
                btnMoodTracker.text = getString(R.string.feeling_today_template, selectedMood)
                btnMoodTracker.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_checkmark)
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(requireContext(), getString(R.string.notifications_enabled), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), getString(R.string.notifications_disabled), Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)
        initializeViews(view)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadAndDisplayDashboardData()

        btnMoodTracker.setOnClickListener {
            val intent = Intent(requireContext(), MoodBoardActivity::class.java)
            moodBoardResultLauncher.launch(intent)
        }

        askForNotificationPermission()
    }

    private fun initializeViews(view: View) {
        btnMoodTracker = view.findViewById(R.id.btnMoodTracker)
        tvPeriodDay = view.findViewById(R.id.tvPeriodDay)
        tvDateRange = view.findViewById(R.id.tvDateRange)
        tvNextPeriod = view.findViewById(R.id.tvNextPeriod)
        tvAvgPeriod = view.findViewById(R.id.tvAvgPeriod)
        tvAvgCycle = view.findViewById(R.id.tvAvgCycle)
        tvHistoryDate = view.findViewById(R.id.tvHistoryDate)
    }

    /**
     * FIXED: Now properly calculates cycle days and handles multiple cycles
     */
    private fun loadAndDisplayDashboardData() {
        // 1. Load the data saved during onboarding
        val prefs = requireActivity().getSharedPreferences("SheSync", Context.MODE_PRIVATE)
        val lastPeriodStartDateMillis = prefs.getLong("lastPeriodStartDate", 0L)
        val periodLength = prefs.getInt("selectedPeriodLength", 5)
        val cycleLength = prefs.getInt("selectedCycleLength", 28)

        if (lastPeriodStartDateMillis == 0L) {
            tvPeriodDay.text = "N/A"
            tvDateRange.text = "Please complete onboarding"
            return
        }

        // 2. Set up calendars with normalized times (midnight)
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val lastPeriodStartCal = Calendar.getInstance().apply {
            timeInMillis = lastPeriodStartDateMillis
        }

        // 3. Calculate days since last period start
        val diffInMillis = today.timeInMillis - lastPeriodStartCal.timeInMillis
        val daysSinceLastPeriod = TimeUnit.MILLISECONDS.toDays(diffInMillis).toInt()

        // 4. Calculate current cycle day (handles multiple cycles)
        val currentCycleDay = (daysSinceLastPeriod % cycleLength) + 1

        // 5. Determine if currently in period phase
        val isInPeriod = currentCycleDay <= periodLength

        // 6. Calculate next period start date
        // Find how many complete cycles have passed
        val completeCycles = daysSinceLastPeriod / cycleLength
        val nextCycleNumber = if (daysSinceLastPeriod % cycleLength == 0 && daysSinceLastPeriod > 0) {
            completeCycles
        } else {
            completeCycles + 1
        }

        val nextPeriodStartCal = Calendar.getInstance().apply {
            timeInMillis = lastPeriodStartDateMillis
            add(Calendar.DAY_OF_YEAR, nextCycleNumber * cycleLength)
        }

        // Calculate days until next period
        val daysUntilNextPeriod = TimeUnit.MILLISECONDS.toDays(
            nextPeriodStartCal.timeInMillis - today.timeInMillis
        ).toInt()

        // 7. Calculate the end date of current/next period for date range display
        val periodEndCal = Calendar.getInstance().apply {
            timeInMillis = if (isInPeriod) {
                // Currently in period - show current period end
                lastPeriodStartCal.timeInMillis
            } else {
                // Not in period - show next period start
                nextPeriodStartCal.timeInMillis
            }
            if (isInPeriod) {
                add(Calendar.DAY_OF_YEAR, completeCycles * cycleLength + periodLength - 1)
            }
        }

        // 8. Format dates for display
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        val nextPeriodDateString = sdf.format(nextPeriodStartCal.time)
        val lastPeriodDateString = sdf.format(lastPeriodStartCal.time)

        // 9. Update all TextViews with correct data
        val cyclePhase = if (isInPeriod) {
            "Period Day ${currentCycleDay} of $periodLength"
        } else {
            "Cycle Day $currentCycleDay"
        }

        tvPeriodDay.text = cyclePhase

        // Display date range based on current phase
        if (isInPeriod) {
            val currentPeriodEnd = sdf.format(periodEndCal.time)
            tvDateRange.text = "$lastPeriodDateString - $currentPeriodEnd (Current Period)"
        } else {
            tvDateRange.text = "Next Period: $nextPeriodDateString (in $daysUntilNextPeriod days)"
        }

        tvNextPeriod.text = nextPeriodDateString
        tvAvgPeriod.text = "$periodLength Days"
        tvAvgCycle.text = "$cycleLength Days"

        // Show the most recent period start in history
        tvHistoryDate.text = lastPeriodDateString
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}