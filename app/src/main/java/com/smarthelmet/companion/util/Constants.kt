package com.smarthelmet.companion.util

/**
 * Application-wide constants.
 * 
 * Centralizing constants makes them easy to find and modify.
 * It also prevents magic numbers/strings scattered throughout the code.
 */
object Constants {
    
    // Database
    const val DATABASE_NAME = "smart_helmet_db"
    
    // Notification
    const val NOTIFICATION_CHANNEL_ID = "smart_helmet_alerts"
    const val ACCIDENT_NOTIFICATION_ID = 1001
    
    // Shared Preferences / DataStore
    const val PREFERENCES_NAME = "smart_helmet_prefs"
    const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    
    // Accident Detection Thresholds
    // These values are used in the mock implementation but would be critical in production
    const val ACCELERATION_THRESHOLD = 30f // m/s² (approximately 3G)
    const val TILT_THRESHOLD = 45f // degrees
    
    // GPS
    const val DEFAULT_LATITUDE = 28.6139 // Delhi, India
    const val DEFAULT_LONGITUDE = 77.2090
    const val GPS_UPDATE_INTERVAL_MS = 3000L // 3 seconds
    
    // Battery
    const val LIPO_MIN_VOLTAGE = 3.0f // Minimum safe voltage for LiPo
    const val LIPO_MAX_VOLTAGE = 4.2f // Maximum voltage (fully charged)
    
    // File Export
    const val EXPORT_FILE_NAME = "smart_helmet_logs.json"
    const val EXPORT_MIME_TYPE = "application/json"
    
    // API (for future use)
    const val API_TIMEOUT_SECONDS = 30L
    const val API_BASE_URL = "https://api.smarthelmet.example.com/"
}
