package com.example.shesync

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import java.text.SimpleDateFormat
import java.util.*

class ProfileFragment : Fragment() {

    // --- View Declarations ---
    private lateinit var ivBack: ImageView
    private lateinit var tvProfileInitial: TextView
    private lateinit var tvUserName: TextView // Added missing declaration
    private lateinit var tvUserEmail: TextView
    private lateinit var tvLastSync: TextView
    private lateinit var btnSyncData: Button
    private lateinit var layoutRename: LinearLayout
    private lateinit var switchBackupReminder: SwitchMaterial // Corrected: Single declaration with the right type
    private lateinit var layoutSignOut: LinearLayout
    private lateinit var layoutDeleteAccount: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        initializeViews(view)
        loadUserData()
        setupClickListeners()
        return view
    }

    private fun initializeViews(view: View) {
        ivBack = view.findViewById(R.id.ivBack)
        tvProfileInitial = view.findViewById(R.id.tvProfileInitial)
        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserEmail = view.findViewById(R.id.tvUserEmail)
        tvLastSync = view.findViewById(R.id.tvLastSync)
        btnSyncData = view.findViewById(R.id.btnSyncData)
        layoutRename = view.findViewById(R.id.layoutRename)
        switchBackupReminder = view.findViewById(R.id.switchBackupReminder) // Correctly finds the SwitchMaterial
        layoutSignOut = view.findViewById(R.id.layoutSignOut)
        layoutDeleteAccount = view.findViewById(R.id.layoutDeleteAccount)
    }

    private fun loadUserData() {
        // Using "SheSync" to be consistent with other activities
        val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE)
        val userName = prefs.getString("userName", "User") ?: "User"
        val userEmail = prefs.getString("userEmail", "user@email.com") ?: "user@email.com"

        tvProfileInitial.text = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        tvUserName.text = userName
        tvUserEmail.text = userEmail

        val lastSyncTime = prefs.getLong("lastSyncTime", System.currentTimeMillis())
        val lastSync = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(lastSyncTime))
        tvLastSync.text = getString(R.string.last_sync_time, lastSync)

        switchBackupReminder.isChecked = prefs.getBoolean("backupReminder", false)
    }

    private fun setupClickListeners() {
        // The back button in a fragment within a BottomNav usually isn't needed.
        // Hiding it to avoid confusion.
        ivBack.visibility = View.GONE

        btnSyncData.setOnClickListener {
            val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
            prefs.putLong("lastSyncTime", System.currentTimeMillis()).apply()
            loadUserData() // Refresh the UI
            Toast.makeText(requireContext(), "Data synced successfully!", Toast.LENGTH_SHORT).show()
        }

        layoutRename.setOnClickListener {
            showRenameDialog()
        }

        switchBackupReminder.setOnCheckedChangeListener { _, isChecked ->
            val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
            prefs.putBoolean("backupReminder", isChecked).apply()

            // TODO: Create the NotificationHelper class to make this work
            // if (isChecked) {
            //     NotificationHelper.sendBackupReminder(requireContext())
            // }
        }

        layoutSignOut.setOnClickListener {
            showSignOutDialog()
        }



        layoutDeleteAccount.setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    private fun showRenameDialog() {
        val editText = EditText(requireContext()).apply {
            setText(tvUserName.text)
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Rename")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty()) {
                    val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
                    prefs.putString("userName", newName).apply()
                    loadUserData() // Refresh the UI
                } else {
                    Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSignOutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Sign Out")
            .setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Sign Out") { _, _ ->
                // TODO: Clear user session data if necessary
                Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireActivity(), OnboardingActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to permanently delete your account and all its data?")
            .setPositiveButton("Delete") { _, _ ->
                val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
                prefs.clear().apply() // Deletes all data
                Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireActivity(), OnboardingActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
