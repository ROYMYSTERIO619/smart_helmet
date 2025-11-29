package com.smarthelmet.companion.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.smarthelmet.companion.data.local.entity.AccidentEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Utility class for exporting accident logs to a JSON file.
 * 
 * This allows users to:
 * - Save their accident history for personal records
 * - Share logs with insurance companies or authorities
 * - Analyze data for research purposes
 * - Backup data before resetting the app
 */
object FileExporter {
    
    /**
     * Export accident logs to a JSON file and return a share intent.
     * 
     * The file is saved to the app's cache directory and can be shared
     * via the Android share sheet (email, cloud storage, etc.).
     * 
     * @param context Android context
     * @param logs List of accident events to export
     * @return Intent for sharing the file, or null if export failed
     */
    suspend fun exportLogsToJson(
        context: Context,
        logs: List<AccidentEvent>
    ): Intent? = withContext(Dispatchers.IO) {
        try {
            // Create a pretty-printed JSON string
            val gson = GsonBuilder().setPrettyPrinting().create()
            
            // Convert logs to a more readable format
            val exportData = logs.map { event ->
                mapOf(
                    "id" to event.id,
                    "timestamp" to formatTimestamp(event.timestamp),
                    "location" to mapOf(
                        "latitude" to event.latitude,
                        "longitude" to event.longitude,
                        "address" to event.address
                    ),
                    "sensorData" to mapOf(
                        "accelerationMagnitude" to event.accelerationMagnitude,
                        "tiltAngle" to event.tiltAngle
                    ),
                    "alert" to mapOf(
                        "type" to event.alertType,
                        "status" to event.status,
                        "details" to event.details
                    )
                )
            }
            
            val jsonString = gson.toJson(exportData)
            
            // Create file in cache directory
            val fileName = "smart_helmet_logs_${System.currentTimeMillis()}.json"
            val file = File(context.cacheDir, fileName)
            file.writeText(jsonString)
            
            // Create a share intent using FileProvider
            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "Smart Helmet Accident Logs")
                putExtra(Intent.EXTRA_TEXT, "Exported ${logs.size} accident log(s)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Format a timestamp to a human-readable string.
     */
    private fun formatTimestamp(timestamp: Long): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return dateFormat.format(Date(timestamp))
    }
}
