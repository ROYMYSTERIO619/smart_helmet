package com.smarthelmet.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing an emergency contact.
 * 
 * Emergency contacts are people who will be notified in case of an accident.
 * One contact can be marked as primary, which will be the fallback contact
 * when the system is in offline mode (GSM/SMS only).
 *
 * @property id Unique identifier for the contact (auto-generated)
 * @property name Full name of the emergency contact
 * @property phoneNumber Phone number in international format (e.g., +1234567890)
 * @property relationship Relationship to the rider (e.g., "Spouse", "Parent", "Friend")
 * @property isPrimary Whether this is the primary fallback contact for offline alerts
 * @property createdAt Timestamp when the contact was added (milliseconds since epoch)
 */
@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    
    val phoneNumber: String,
    
    val relationship: String,
    
    val isPrimary: Boolean = false,
    
    val createdAt: Long = System.currentTimeMillis()
)
