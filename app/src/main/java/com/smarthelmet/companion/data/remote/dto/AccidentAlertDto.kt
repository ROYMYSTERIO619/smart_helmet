package com.smarthelmet.companion.data.remote.dto

/**
 * Data Transfer Object for accident alert API requests.
 * 
 * This DTO is used when sending accident alerts to a cloud backend.
 * In the current implementation, this is mocked, but in production it would
 * be sent to a real API endpoint that could:
 * - Notify emergency services
 * - Send push notifications to emergency contacts
 * - Store the event in a cloud database for analytics
 * - Trigger additional safety protocols
 *
 * @property timestamp When the accident occurred (ISO 8601 format)
 * @property latitude GPS latitude
 * @property longitude GPS longitude
 * @property accelerationMagnitude Peak acceleration in m/s²
 * @property tiltAngle Helmet tilt in degrees
 * @property emergencyContacts List of phone numbers to notify
 */
data class AccidentAlertRequest(
    val timestamp: String,
    val latitude: Double,
    val longitude: Double,
    val accelerationMagnitude: Float,
    val tiltAngle: Float,
    val emergencyContacts: List<String>
)

/**
 * Data Transfer Object for accident alert API responses.
 *
 * @property success Whether the alert was successfully processed
 * @property message Response message from the server
 * @property alertId Unique ID assigned to this alert by the server
 */
data class AccidentAlertResponse(
    val success: Boolean,
    val message: String,
    val alertId: String?
)
