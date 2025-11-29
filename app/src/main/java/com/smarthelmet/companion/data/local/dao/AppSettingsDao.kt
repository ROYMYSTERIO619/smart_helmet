package com.smarthelmet.companion.data.local.dao

import androidx.room.*
import com.smarthelmet.companion.data.local.entity.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for app settings.
 * 
 * This is a single-row table that stores user preferences and app configuration.
 * Settings are persisted across app sessions.
 */
@Dao
interface AppSettingsDao {
    
    /**
     * Get the current app settings as a Flow.
     * Since this is a single-row table, it always returns the settings with id=1.
     *
     * @return Flow emitting the current settings, or null if not initialized
     */
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettings(): Flow<AppSettings?>
    
    /**
     * Insert or update app settings.
     * Uses REPLACE strategy to ensure only one row exists.
     *
     * @param settings The new settings
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSettings(settings: AppSettings)
    
    /**
     * Reset settings to default values.
     * This deletes the current settings row, which will cause the app
     * to recreate it with default values on next access.
     */
    @Query("DELETE FROM app_settings")
    suspend fun resetSettings()
}
