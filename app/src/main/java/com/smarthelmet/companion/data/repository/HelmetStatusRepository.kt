package com.smarthelmet.companion.data.repository

import com.smarthelmet.companion.data.local.dao.HelmetStatusDao
import com.smarthelmet.companion.data.local.entity.HelmetStatus
import com.smarthelmet.companion.data.remote.mock.MockHelmetService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing helmet status.
 * 
 * This repository provides:
 * - Current helmet status as a reactive Flow
 * - Periodic status updates (simulated in mock, real in production)
 * - Methods to start/stop status monitoring
 * 
 * **How This Works in Production:**
 * 1. Start monitoring when app launches or user navigates to relevant screens
 * 2. Bluetooth/Wi-Fi service continuously receives data from ESP32
 * 3. Parse incoming data and update the database
 * 4. UI automatically updates via Flow observation
 * 5. Stop monitoring when app goes to background to save battery
 */
interface HelmetStatusRepository {
    /**
     * Get the current helmet status as a Flow.
     * UI can collect this Flow to reactively update when status changes.
     */
    fun getHelmetStatus(): Flow<HelmetStatus?>
    
    /**
     * Manually update the helmet status.
     * In production, this would be called by the Bluetooth service.
     */
    suspend fun updateHelmetStatus(status: HelmetStatus)
    
    /**
     * Start periodic status monitoring.
     * In the mock implementation, this generates new status every few seconds.
     * In production, this would start the Bluetooth connection and listeners.
     */
    suspend fun startStatusMonitoring()
    
    /**
     * Stop status monitoring.
     * Should be called when the app goes to background or is destroyed.
     */
    fun stopStatusMonitoring()
}

/**
 * Implementation of HelmetStatusRepository using mock data.
 * 
 * **Replacing with Real Hardware:**
 * 1. Inject a BluetoothHelmetService instead of MockHelmetService
 * 2. In startStatusMonitoring(), initiate Bluetooth connection
 * 3. Set up GATT characteristic notifications
 * 4. When data arrives, parse it and call updateHelmetStatus()
 * 5. In stopStatusMonitoring(), disconnect Bluetooth
 */
@Singleton
class HelmetStatusRepositoryImpl @Inject constructor(
    private val helmetStatusDao: HelmetStatusDao,
    private val mockHelmetService: MockHelmetService
) : HelmetStatusRepository {
    
    // Coroutine job for periodic updates
    private var monitoringJob: Job? = null
    
    // Coroutine scope for background work
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    override fun getHelmetStatus(): Flow<HelmetStatus?> {
        return helmetStatusDao.getHelmetStatus()
    }
    
    override suspend fun updateHelmetStatus(status: HelmetStatus) {
        helmetStatusDao.updateHelmetStatus(status)
    }
    
    override suspend fun startStatusMonitoring() {
        // Stop any existing monitoring
        stopStatusMonitoring()
        
        // Start a new monitoring job
        monitoringJob = scope.launch {
            // Initialize with a status if none exists
            val initialStatus = mockHelmetService.generateMockHelmetStatus()
            helmetStatusDao.updateHelmetStatus(initialStatus)
            
            // Continuously update status every 3 seconds
            // In production, this would be event-driven (data arrives from ESP32)
            while (isActive) {
                delay(3000) // 3 second interval
                
                val newStatus = mockHelmetService.generateMockHelmetStatus()
                helmetStatusDao.updateHelmetStatus(newStatus)
            }
        }
    }
    
    override fun stopStatusMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
    }
}
