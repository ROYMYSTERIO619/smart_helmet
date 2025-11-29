package com.smarthelmet.companion

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for the Smart Helmet Companion app.
 * 
 * This class is annotated with @HiltAndroidApp to enable Hilt dependency injection
 * throughout the app. Hilt will generate the necessary code to provide dependencies
 * to Activities, ViewModels, and other components.
 * 
 * The onCreate() method is called when the app process is created, making it
 * the perfect place for one-time initialization tasks like creating notification channels.
 */
@HiltAndroidApp
class SmartHelmetApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Create notification channel for accident alerts
        createNotificationChannel()
    }
    
    /**
     * Create a notification channel for accident alerts.
     * 
     * Notification channels are required for Android 8.0 (API 26) and above.
     * They allow users to control notification settings per channel.
     * 
     * For the smart helmet, we create a high-priority channel for accident alerts
     * to ensure they are delivered immediately and prominently.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = getString(R.string.default_notification_channel_id)
            val channelName = "Accident Alerts"
            val channelDescription = "Critical notifications for detected accidents"
            val importance = NotificationManager.IMPORTANCE_HIGH // High priority for safety
            
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = channelDescription
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}
