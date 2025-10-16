package com.example.shesync

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.text.InputType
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
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvLastSync: TextView
    private lateinit var btnSyncData: Button
    private lateinit var layoutRename: LinearLayout
    // NEW: Declarations for the new layouts
    private lateinit var layoutChangeEmail: LinearLayout
    private lateinit var layoutChangePassword: LinearLayout
    private lateinit var switchBackupReminder: SwitchMaterial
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
        // NEW: Initialize the new layouts
        layoutChangeEmail = view.findViewById(R.id.layoutChangeEmail)
        layoutChangePassword = view.findViewById(R.id.layoutChangePassword)
        switchBackupReminder = view.findViewById(R.id.switchBackupReminder)
        layoutSignOut = view.findViewById(R.id.layoutSignOut)
        layoutDeleteAccount = view.findViewById(R.id.layoutDeleteAccount)
    }

    private fun loadUserData() {
        val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE)
        val userName = prefs.getString("userName", "User") ?: "User"
        val userEmail = prefs.getString("userEmail", "user@email.com") ?: "user@email.com"

        tvProfileInitial.text = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        tvUserName.text = userName
        tvUserEmail.text = userEmail

        val lastSyncTime = prefs.getLong("lastSyncTime", System.currentTimeMillis())
        val lastSync = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(lastSyncTime))
        // Note: Make sure 'last_sync_time' string resource exists and has a placeholder like "Last sync: %1$s"
        tvLastSync.text = getString(R.string.last_sync_time, lastSync)

        switchBackupReminder.isChecked = prefs.getBoolean("backupReminder", false)
    }

    private fun setupClickListeners() {
        ivBack.visibility = View.GONE

        btnSyncData.setOnClickListener {
            val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
            prefs.putLong("lastSyncTime", System.currentTimeMillis()).apply()
            loadUserData()
            Toast.makeText(requireContext(), "Data synced successfully!", Toast.LENGTH_SHORT).show()
        }

        layoutRename.setOnClickListener {
            showRenameDialog()
        }

        // NEW: Set click listeners for the new layouts
        layoutChangeEmail.setOnClickListener {
            showChangeEmailDialog()
        }

        layoutChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        switchBackupReminder.setOnCheckedChangeListener { _, isChecked ->
            val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
            prefs.putBoolean("backupReminder", isChecked).apply()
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
                    loadUserData()
                } else {
                    Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // NEW: Dialog function to change the email
    private fun showChangeEmailDialog() {
        val emailEditText = EditText(requireContext()).apply {
            setText(tvUserEmail.text)
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Change Email")
            .setView(emailEditText)
            .setPositiveButton("Save") { _, _ ->
                val newEmail = emailEditText.text.toString().trim()
                // Simple email validation
                if (newEmail.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                    val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
                    prefs.putString("userEmail", newEmail).apply()
                    loadUserData() // Refresh UI
                    Toast.makeText(requireContext(), "Email updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Please enter a valid email", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // NEW: Dialog function to change the password
    private fun showChangePasswordDialog() {
        val passwordEditText = EditText(requireContext()).apply {
            hint = "Enter new password"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Change Password")
            .setView(passwordEditText)
            .setPositiveButton("Save") { _, _ ->
                val newPassword = passwordEditText.text.toString().trim()
                // Simple password validation (e.g., must not be empty)
                if (newPassword.isNotEmpty()) {
                    val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE).edit()
                    prefs.putString("userPassword", newPassword).apply() // Storing password (ensure this is secure for a real app)
                    Toast.makeText(requireContext(), "Password updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Password cannot be empty", Toast.LENGTH_SHORT).show()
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
                prefs.clear().apply()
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

