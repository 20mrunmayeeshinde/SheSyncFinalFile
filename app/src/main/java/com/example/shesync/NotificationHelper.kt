package com.example.shesync

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {

    fun sendBackupReminder(context: Context) {
        sendNotification(
            context,
            channelId = "backup_reminder_channel",
            channelName = "Backup Reminders",
            notificationId = 101,
            title = "SheSync Backup Reminder",
            message = "Don't forget to sync your data to keep it safe!"
        )
    }

    fun sendPeriodReminder(context: Context) {
        sendNotification(
            context,
            channelId = "period_reminder_channel",
            channelName = "Period Reminders",
            notificationId = 102,
            title = "SheSync Period Reminder",
            message = "🌸 Time to check your period tracker!"
        )
    }

    fun sendHydrationReminder(context: Context) {
        sendNotification(
            context,
            channelId = "hydration_reminder_channel",
            channelName = "Hydration Reminders",
            notificationId = 103,
            title = "SheSync Hydration Reminder",
            message = "💧 Drink water and stay hydrated!"
        )
    }

    fun sendMoodReminder(context: Context) {
        sendNotification(
            context,
            channelId = "mood_reminder_channel",
            channelName = "Mood Reminders",
            notificationId = 104,
            title = "SheSync Mood Reminder",
            message = "😊 Track your mood today!"
        )
    }

    fun sendSelfCareReminder(context: Context) {
        sendNotification(
            context,
            channelId = "selfcare_reminder_channel",
            channelName = "Self Care Reminders",
            notificationId = 105,
            title = "SheSync Self Care Reminder",
            message = "🌺 Take some time for yourself today!"
        )
    }

    private fun sendNotification(
        context: Context,
        channelId: String,
        channelName: String,
        notificationId: Int,
        title: String,
        message: String
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "$channelName notifications"
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_icon) // Make sure you have this icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }
}
