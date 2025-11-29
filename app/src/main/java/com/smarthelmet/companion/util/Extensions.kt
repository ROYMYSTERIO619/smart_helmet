package com.smarthelmet.companion.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Extension functions for common operations.
 * 
 * Extension functions add new functionality to existing classes without modifying them.
 * They make code more readable and reusable.
 */

/**
 * Format a timestamp (milliseconds since epoch) to a readable date string.
 * 
 * @param pattern Date format pattern (default: "MMM dd, yyyy HH:mm")
 * @return Formatted date string
 */
fun Long.toDateString(pattern: String = "MMM dd, yyyy HH:mm"): String {
    val dateFormat = SimpleDateFormat(pattern, Locale.getDefault())
    return dateFormat.format(Date(this))
}

/**
 * Format a timestamp to show relative time (e.g., "2 hours ago", "Yesterday").
 * 
 * @return Relative time string
 */
fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    
    return when {
        diff < 60_000 -> "Just now" // Less than 1 minute
        diff < 3600_000 -> "${diff / 60_000} minutes ago" // Less than 1 hour
        diff < 86400_000 -> "${diff / 3600_000} hours ago" // Less than 1 day
        diff < 172800_000 -> "Yesterday" // Less than 2 days
        diff < 604800_000 -> "${diff / 86400_000} days ago" // Less than 1 week
        else -> toDateString("MMM dd, yyyy") // Older than 1 week
    }
}

/**
 * Calculate battery percentage from voltage.
 * 
 * For LiPo batteries:
 * - 3.0V = 0% (minimum safe voltage)
 * - 4.2V = 100% (fully charged)
 * 
 * @return Battery percentage (0-100)
 */
fun Float.toBatteryPercentage(): Int {
    val minVoltage = Constants.LIPO_MIN_VOLTAGE
    val maxVoltage = Constants.LIPO_MAX_VOLTAGE
    val percentage = ((this - minVoltage) / (maxVoltage - minVoltage) * 100).toInt()
    return percentage.coerceIn(0, 100)
}

/**
 * Format a phone number for display.
 * 
 * This is a simple formatter. In production, you might want to use
 * PhoneNumberUtils or a library like libphonenumber for proper formatting.
 * 
 * @return Formatted phone number
 */
fun String.formatPhoneNumber(): String {
    // Remove all non-digit characters
    val digits = this.filter { it.isDigit() }
    
    // Simple formatting for 10-digit numbers (US format)
    return when (digits.length) {
        10 -> "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
        11 -> "+${digits[0]} (${digits.substring(1, 4)}) ${digits.substring(4, 7)}-${digits.substring(7)}"
        else -> this // Return original if not a standard format
    }
}

/**
 * Validate if a string is a valid phone number.
 * 
 * Simple validation: must contain at least 10 digits.
 * 
 * @return True if valid, false otherwise
 */
fun String.isValidPhoneNumber(): Boolean {
    val digits = this.filter { it.isDigit() }
    return digits.length >= 10
}

/**
 * Validate if a string is not empty or blank.
 * 
 * @return True if not empty/blank, false otherwise
 */
fun String.isNotEmptyOrBlank(): Boolean {
    return this.isNotEmpty() && this.isNotBlank()
}
