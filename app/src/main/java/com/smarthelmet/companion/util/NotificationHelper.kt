package com.smarthelmet.companion.util

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.smarthelmet.companion.MainActivity
import com.smarthelmet.companion.R

/**
 * Helper class for creating and showing notifications.
 * 
 * This is used to alert the user when an accident is detected.
 * Notifications are high-priority to ensure they are delivered immediately.
 */
object NotificationHelper {
    
    /**
     * Show an accident alert notification.
     * 
     * This notification:
     * - Has high priority (appears as heads-up notification)
     * - Vibrates and shows lights
     * - Opens the app when tapped
     * - Shows accident details in the notification
     * 
     * @param context Android context
     * @param title Notification title (e.g., "Accident Detected!")
     * @param message Notification message (e.g., location and time)
     */
    fun showAccidentNotification(
        context: Context,
        title: String,
        message: String
    ) {
        val channelId = context.getString(R.string.default_notification_channel_id)
        
        // Create an intent to open the app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Use app icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // High priority for safety
            .setCategory(NotificationCompat.CATEGORY_ALARM) // Alarm category
            .setAutoCancel(true) // Dismiss when tapped
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 500, 200, 500)) // Vibration pattern
            .build()
        
        // Show the notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(Constants.ACCIDENT_NOTIFICATION_ID, notification)
    }
}
