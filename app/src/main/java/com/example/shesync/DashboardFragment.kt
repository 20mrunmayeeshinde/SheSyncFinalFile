package com.example.shesync

// Make sure these imports are added at the top
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class DashboardFragment : Fragment() {

    // 1. ADD THIS LAUNCHER AT THE TOP OF YOUR CLASS
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(requireContext(), "Notifications enabled!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Notifications were disabled.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Your existing code ---
        val tvPeriodDay = view.findViewById<TextView>(R.id.tvPeriodDay)
        val tvAvgPeriod = view.findViewById<TextView>(R.id.tvAvgPeriod)
        val tvAvgCycle = view.findViewById<TextView>(R.id.tvAvgCycle)
        val layoutMoodTracker = view.findViewById<LinearLayout>(R.id.layoutMoodTracker)

        val prefs = requireActivity().getSharedPreferences("SheSync", Context.MODE_PRIVATE)
        val periodDuration = prefs.getInt("periodDuration", 5)
        val cycleLength = prefs.getInt("cycleLength", 28)

        tvPeriodDay.text = "Cycle Day 1"
        tvAvgPeriod.text = "$periodDuration Days"
        tvAvgCycle.text = "$cycleLength Days"

        layoutMoodTracker.setOnClickListener {
            startActivity(Intent(requireContext(), MoodBoardActivity::class.java))
        }
        // --- End of your existing code ---


        // 2. ADD THIS FUNCTION CALL AT THE END OF onViewCreated
        askForNotificationPermission()
    }

    // 3. ADD THIS ENTIRE FUNCTION TO YOUR CLASS
    private fun askForNotificationPermission() {
        // This is only needed for Android 13 (API 33) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if permission has NOT been granted yet
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                // Launch the official system permission dialog
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}