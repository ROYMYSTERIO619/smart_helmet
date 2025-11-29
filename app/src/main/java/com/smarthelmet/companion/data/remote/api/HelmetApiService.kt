package com.smarthelmet.companion.data.remote.api

import com.smarthelmet.companion.data.remote.dto.AccidentAlertRequest
import com.smarthelmet.companion.data.remote.dto.AccidentAlertResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Retrofit API service interface for helmet cloud integration.
 * 
 * This interface defines the API endpoints that would be used to communicate
 * with a cloud backend for the smart helmet system. In the current implementation,
 * these are not actually called (or use mock implementations), but the structure
 * is in place for future integration.
 * 
 * **Future Integration:**
 * To connect to a real backend:
 * 1. Deploy a server with these endpoints (e.g., using Node.js, Python Flask, or Kotlin Ktor)
 * 2. Update the BASE_URL in NetworkModule to point to your server
 * 3. Implement authentication (add Authorization headers)
 * 4. Handle network errors and retries appropriately
 * 
 * **Suggested Backend Features:**
 * - User authentication and account management
 * - Cloud storage of accident logs for multi-device access
 * - Real-time helmet status monitoring
 * - Analytics dashboard for ride statistics
 * - Integration with emergency services APIs
 * - Family/friend tracking features
 */
@Suppress("unused")
interface HelmetApiService {
    
    /**
     * Send an accident alert to the cloud backend.
     * 
     * The backend should:
     * - Store the accident event
     * - Notify emergency contacts via push notifications or SMS
     * - Optionally notify emergency services
     * - Return a unique alert ID for tracking
     *
     * @param request The accident alert data
     * @return Response containing success status and alert ID
     */
    @POST("/api/v1/accident-alert")
    suspend fun sendAccidentAlert(
        @Body request: AccidentAlertRequest
    ): Response<AccidentAlertResponse>
    
    /**
     * Get the current helmet status from the cloud.
     * This could be used if the helmet sends data directly to the cloud
     * instead of (or in addition to) the phone.
     *
     * @return Response containing helmet status data
     */
    @GET("/api/v1/helmet/status")
    suspend fun getHelmetStatus(): Response<Map<String, Any>>
    
    /**
     * Sync accident logs with the cloud.
     * This allows users to access their accident history from multiple devices.
     *
     * @return Response containing synced logs
     */
    @GET("/api/v1/logs/sync")
    suspend fun syncLogs(): Response<List<Map<String, Any>>>
}
