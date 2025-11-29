package com.smarthelmet.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing app settings and user preferences.
 * 
 * This is a single-row table storing user configuration. Settings are persisted
 * across app sessions and can be modified from the Settings screen.
 *
 * @property id Always 1 (single row table)
 * @property notificationsEnabled Whether to show accident alert notifications
 * @property testModeEnabled Whether test/simulation mode is active (allows triggering fake accidents)
 * @property isDarkTheme Whether to use dark theme (true) or light theme (false)
 * @property autoExportLogs Whether to automatically export accident logs periodically
 */
@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 1, // Single row table
    
    val notificationsEnabled: Boolean = true,
    
    val testModeEnabled: Boolean = false,
    
    val isDarkTheme: Boolean = false,
    
    val autoExportLogs: Boolean = false
)
