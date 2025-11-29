package com.smarthelmet.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing an accident event log.
 * 
 * Each accident event is recorded with sensor data, location information,
 * and alert status. This allows users to review past incidents and verify
 * that emergency alerts were sent successfully.
 *
 * @property id Unique identifier for the event (auto-generated)
 * @property timestamp When the accident was detected (milliseconds since epoch)
 * @property latitude GPS latitude coordinate at the time of accident
 * @property longitude GPS longitude coordinate at the time of accident
 * @property address Human-readable address (reverse geocoded from lat/long, may be null)
 * @property accelerationMagnitude Peak acceleration magnitude in m/s² that triggered detection
 * @property tiltAngle Helmet tilt angle in degrees at the time of accident
 * @property alertType Type of alert sent (ONLINE, OFFLINE_SMS, or FAILED)
 * @property status Current status of the alert (SENT, FAILED, or SIMULATED)
 * @property details Additional details or error messages about the event
 */
@Entity(tableName = "accident_events")
data class AccidentEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val timestamp: Long,
    
    val latitude: Double,
    
    val longitude: Double,
    
    val address: String? = null,
    
    val accelerationMagnitude: Float,
    
    val tiltAngle: Float,
    
    val alertType: String, // "ONLINE", "OFFLINE_SMS", "FAILED"
    
    val status: String, // "SENT", "FAILED", "SIMULATED"
    
    val details: String? = null
)
