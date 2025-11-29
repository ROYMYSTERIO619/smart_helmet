package com.smarthelmet.companion.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.smarthelmet.companion.data.local.dao.*
import com.smarthelmet.companion.data.local.entity.*

/**
 * Room database for the Smart Helmet Companion app.
 * 
 * This database stores all local data including:
 * - Emergency contacts
 * - Accident event logs
 * - Current helmet status
 * - App settings
 * 
 * The database is created as a singleton via Hilt dependency injection.
 * 
 * **Migration Strategy:**
 * Currently at version 1. When schema changes are needed:
 * 1. Increment the version number
 * 2. Add a Migration object to handle the schema change
 * 3. Provide the migration in the DatabaseModule
 * 
 * **Extension Point for Real Hardware:**
 * When integrating with real ESP32 hardware, you may want to add:
 * - A table for raw sensor data (MPU6050 readings)
 * - A table for GPS waypoints/route history
 * - A table for GSM message queue (pending SMS to send)
 * 
 * @property emergencyContactDao DAO for emergency contacts
 * @property accidentEventDao DAO for accident event logs
 * @property helmetStatusDao DAO for helmet status
 * @property appSettingsDao DAO for app settings
 */
@Database(
    entities = [
        EmergencyContact::class,
        AccidentEvent::class,
        HelmetStatus::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SmartHelmetDatabase : RoomDatabase() {
    
    /**
     * Provides access to emergency contact operations.
     */
    abstract fun emergencyContactDao(): EmergencyContactDao
    
    /**
     * Provides access to accident event operations.
     */
    abstract fun accidentEventDao(): AccidentEventDao
    
    /**
     * Provides access to helmet status operations.
     */
    abstract fun helmetStatusDao(): HelmetStatusDao
    
    /**
     * Provides access to app settings operations.
     */
    abstract fun appSettingsDao(): AppSettingsDao
    
    companion object {
        /**
         * Database name used when creating the Room database instance.
         */
        const val DATABASE_NAME = "smart_helmet_db"
    }
}
