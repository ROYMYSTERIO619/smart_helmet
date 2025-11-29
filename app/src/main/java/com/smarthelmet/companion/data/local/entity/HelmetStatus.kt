package com.smarthelmet.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing the current helmet status.
 * 
 * This is a single-row table that stores the most recent status information
 * from the smart helmet. In the current implementation, this data is simulated,
 * but in a production system, it would be updated via Bluetooth/Wi-Fi from the
 * ESP32 microcontroller.
 * 
 * The helmet status includes:
 * - Connection state (is the helmet paired and communicating?)
 * - Battery information (percentage and voltage)
 * - GPS lock status and current location
 * - GSM signal strength
 * - Current speed (derived from GPS)
 *
 * @property id Always 1 (single row table)
 * @property isConnected Whether the helmet is currently connected to the phone
 * @property batteryPercentage Estimated battery percentage (0-100)
 * @property batteryVoltage Current battery voltage (typically 3.0V - 4.2V for LiPo)
 * @property hasGpsLock Whether the GPS module has acquired satellite lock
 * @property gsmSignalStrength GSM signal strength (0-31, where 31 is strongest)
 * @property latitude Current GPS latitude (null if no lock)
 * @property longitude Current GPS longitude (null if no lock)
 * @property speed Current speed in km/h (null if no GPS lock)
 * @property lastUpdated Timestamp of the last status update (milliseconds since epoch)
 */
@Entity(tableName = "helmet_status")
data class HelmetStatus(
    @PrimaryKey
    val id: Int = 1, // Single row table
    
    val isConnected: Boolean,
    
    val batteryPercentage: Int,
    
    val batteryVoltage: Float,
    
    val hasGpsLock: Boolean,
    
    val gsmSignalStrength: Int, // 0-31 scale
    
    val latitude: Double? = null,
    
    val longitude: Double? = null,
    
    val speed: Float? = null, // km/h
    
    val lastUpdated: Long
)
