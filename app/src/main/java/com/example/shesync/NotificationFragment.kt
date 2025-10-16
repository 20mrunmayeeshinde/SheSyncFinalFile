package com.example.shesync

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class NotificationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnTestPeriodReminder = view.findViewById<Button>(R.id.btnTestPeriodReminder)
        val btnTestHydrationReminder = view.findViewById<Button>(R.id.btnTestHydrationReminder)
        val btnTestBackupReminder = view.findViewById<Button>(R.id.btnTestBackupReminder)
        val btnTestMoodReminder = view.findViewById<Button>(R.id.btnTestMoodReminder)
        val btnTestSelfCareReminder = view.findViewById<Button>(R.id.btnTestSelfCareReminder)

        btnTestPeriodReminder.setOnClickListener {
            checkNotificationPermissionAndSend(requireContext()) {
                NotificationHelper.sendPeriodReminder(requireContext())
            }
        }

        btnTestHydrationReminder.setOnClickListener {
            checkNotificationPermissionAndSend(requireContext()) {
                NotificationHelper.sendHydrationReminder(requireContext())
            }
        }

        btnTestBackupReminder.setOnClickListener {
            checkNotificationPermissionAndSend(requireContext()) {
                NotificationHelper.sendBackupReminder(requireContext())
            }
        }

        btnTestMoodReminder.setOnClickListener {
            checkNotificationPermissionAndSend(requireContext()) {
                NotificationHelper.sendMoodReminder(requireContext())
            }
        }

        btnTestSelfCareReminder.setOnClickListener {
            checkNotificationPermissionAndSend(requireContext()) {
                NotificationHelper.sendSelfCareReminder(requireContext())
            }
        }
    }

    private fun checkNotificationPermissionAndSend(context: Context, sendNotification: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                sendNotification()
            } else {
                NotificationPermissionDialog().show(
                    (context as androidx.fragment.app.FragmentActivity).supportFragmentManager,
                    "NotificationPermissionDialog"
                )
            }
        } else {
            sendNotification()
        }
    }
}
