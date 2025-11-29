package com.smarthelmet.companion.data.remote.mock

import com.smarthelmet.companion.data.local.entity.HelmetStatus
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Mock service that simulates helmet hardware data.
 * 
 * In a real implementation, this would be replaced with:
 * - Bluetooth service to communicate with ESP32
 * - Wi-Fi service for local network communication
 * - Serial communication if using USB OTG
 * 
 * This mock service generates realistic-looking data for demonstration purposes.
 * 
 * **How to Replace with Real Hardware:**
 * 
 * 1. **Bluetooth Integration:**
 *    - Use Android Bluetooth APIs (BluetoothGatt, BluetoothGattCallback)
 *    - Pair with ESP32 using its MAC address
 *    - Define a custom GATT service with characteristics for:
 *      - Battery voltage (read)
 *      - GPS coordinates (read/notify)
 *      - MPU6050 data (read/notify)
 *      - GSM signal (read)
 *    - Parse incoming byte arrays into structured data
 * 
 * 2. **Wi-Fi Integration:**
 *    - ESP32 runs a web server or MQTT broker
 *    - Android app connects via HTTP or MQTT client
 *    - Subscribe to topics or poll endpoints for status updates
 * 
 * 3. **Data Format:**
 *    - Define a protocol (e.g., JSON over Bluetooth, Protobuf, or custom binary)
 *    - Example JSON: {"battery": 3.8, "gps": {"lat": 12.34, "lon": 56.78}, "mpu": {...}}
 */
@Singleton
class MockHelmetService @Inject constructor() {
    
    // Simulated state
    private var isConnected = true
    private var batteryVoltage = 3.8f
    private var currentLat = 28.6139 // Delhi, India (default location)
    private var currentLon = 77.2090
    
    /**
     * Generate a mock helmet status with realistic values.
     * 
     * This simulates what you would receive from the ESP32 in a real system.
     * Values change slightly on each call to simulate real-time updates.
     *
     * @return Simulated helmet status
     */
    fun generateMockHelmetStatus(): HelmetStatus {
        // Simulate battery drain (very slow)
        batteryVoltage = (batteryVoltage - Random.nextFloat() * 0.001f).coerceIn(3.0f, 4.2f)
        
        // Simulate slight GPS movement (drift)
        currentLat += (Random.nextFloat() - 0.5f) * 0.0001
        currentLon += (Random.nextFloat() - 0.5f) * 0.0001
        
        // Calculate battery percentage (LiPo: 3.0V = 0%, 4.2V = 100%)
        val batteryPercentage = ((batteryVoltage - 3.0f) / 1.2f * 100).toInt().coerceIn(0, 100)
        
        // Simulate occasional GPS lock loss
        val hasGpsLock = Random.nextFloat() > 0.05f // 95% chance of GPS lock
        
        // Simulate GSM signal strength (0-31 scale)
        val gsmSignal = Random.nextInt(15, 31)
        
        // Simulate speed (0-60 km/h, mostly low speeds)
        val speed = if (hasGpsLock) Random.nextFloat() * 30f else null
        
        return HelmetStatus(
            id = 1,
            isConnected = isConnected,
            batteryPercentage = batteryPercentage,
            batteryVoltage = batteryVoltage,
            hasGpsLock = hasGpsLock,
            gsmSignalStrength = gsmSignal,
            latitude = if (hasGpsLock) currentLat else null,
            longitude = if (hasGpsLock) currentLon else null,
            speed = speed,
            lastUpdated = System.currentTimeMillis()
        )
    }
    
    /**
     * Simulate an accident detection event.
     * 
     * In a real system, this would be triggered by:
     * - MPU6050 detecting sudden deceleration (e.g., > 3G)
     * - Gyroscope detecting rapid rotation (helmet flying off)
     * - Combination of both with machine learning classification
     * 
     * **Real Accident Detection Algorithm:**
     * 1. Continuously read MPU6050 at high frequency (100-200 Hz)
     * 2. Calculate acceleration magnitude: sqrt(ax² + ay² + az²)
     * 3. If magnitude > threshold (e.g., 30 m/s²), potential accident
     * 4. Check gyroscope for rotation (helmet tumbling)
     * 5. Apply filtering to avoid false positives (bumps, potholes)
     * 6. Use a state machine with cooldown period
     * 7. Optional: ML model trained on real accident data
     *
     * @return Pair of (acceleration magnitude, tilt angle) simulating sensor readings
     */
    suspend fun simulateAccidentDetection(): Pair<Float, Float> {
        // Simulate processing delay
        delay(100)
        
        // Generate realistic accident values
        // Acceleration: 30-80 m/s² (3-8 G-forces)
        val accelerationMagnitude = Random.nextFloat() * 50f + 30f
        
        // Tilt: 45-180 degrees (helmet has fallen or rotated significantly)
        val tiltAngle = Random.nextFloat() * 135f + 45f
        
        return Pair(accelerationMagnitude, tiltAngle)
    }
    
    /**
     * Generate mock GPS coordinates.
     * 
     * In a real system, this would come from the NEO-6 GPS module via ESP32.
     * The ESP32 would parse NMEA sentences from the GPS and send coordinates
     * to the phone.
     *
     * @return Pair of (latitude, longitude)
     */
    fun generateGpsCoordinates(): Pair<Double, Double> {
        return Pair(currentLat, currentLon)
    }
    
    /**
     * Simulate connection status toggle.
     * Useful for testing disconnection scenarios.
     */
    fun toggleConnection() {
        isConnected = !isConnected
    }
    
    /**
     * Reset battery to full charge (for testing).
     */
    fun resetBattery() {
        batteryVoltage = 4.2f
    }
}
