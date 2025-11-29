package com.smarthelmet.companion.data.repository

import com.smarthelmet.companion.data.local.dao.AppSettingsDao
import com.smarthelmet.companion.data.local.entity.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing app settings and user preferences.
 * 
 * This repository ensures settings are persisted across app sessions
 * and provides a reactive way to observe setting changes.
 */
interface SettingsRepository {
    /**
     * Get current app settings as a Flow.
     * If settings don't exist, returns default settings.
     */
    fun getSettings(): Flow<AppSettings>
    
    /**
     * Update app settings.
     */
    suspend fun updateSettings(settings: AppSettings)
    
    /**
     * Reset settings to default values.
     */
    suspend fun resetSettings()
}

/**
 * Implementation of SettingsRepository using Room database.
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: AppSettingsDao
) : SettingsRepository {
    
    override fun getSettings(): Flow<AppSettings> {
        // If settings don't exist in DB, return default settings
        return settingsDao.getSettings().map { settings ->
            settings ?: AppSettings() // Use default values from entity
        }
    }
    
    override suspend fun updateSettings(settings: AppSettings) {
        settingsDao.updateSettings(settings)
    }
    
    override suspend fun resetSettings() {
        settingsDao.resetSettings()
        // Insert default settings
        settingsDao.updateSettings(AppSettings())
    }
}
