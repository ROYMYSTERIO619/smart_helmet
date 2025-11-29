package com.smarthelmet.companion.data.local.dao

import androidx.room.*
import com.smarthelmet.companion.data.local.entity.AccidentEvent
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for accident event logs.
 * 
 * Provides methods to store and retrieve accident events. Each event represents
 * a detected accident with associated sensor data, location, and alert status.
 */
@Dao
interface AccidentEventDao {
    
    /**
     * Get all accident events as a Flow.
     * Events are ordered by timestamp (most recent first).
     *
     * @return Flow emitting list of all accident events
     */
    @Query("SELECT * FROM accident_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<AccidentEvent>>
    
    /**
     * Get a specific accident event by ID.
     *
     * @param eventId The ID of the event to retrieve
     * @return Flow emitting the event, or null if not found
     */
    @Query("SELECT * FROM accident_events WHERE id = :eventId")
    fun getEventById(eventId: Long): Flow<AccidentEvent?>
    
    /**
     * Get accident events within a specific time range.
     * Useful for filtering logs by date.
     *
     * @param startTime Start of the time range (milliseconds since epoch)
     * @param endTime End of the time range (milliseconds since epoch)
     * @return Flow emitting list of events in the time range
     */
    @Query("SELECT * FROM accident_events WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getEventsByTimeRange(startTime: Long, endTime: Long): Flow<List<AccidentEvent>>
    
    /**
     * Get events by alert type (e.g., only ONLINE alerts or only OFFLINE_SMS alerts).
     *
     * @param alertType The type of alert to filter by ("ONLINE", "OFFLINE_SMS", "FAILED")
     * @return Flow emitting list of events matching the alert type
     */
    @Query("SELECT * FROM accident_events WHERE alertType = :alertType ORDER BY timestamp DESC")
    fun getEventsByAlertType(alertType: String): Flow<List<AccidentEvent>>
    
    /**
     * Insert a new accident event.
     *
     * @param event The accident event to insert
     * @return The ID of the newly inserted event
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: AccidentEvent): Long
    
    /**
     * Update an existing accident event.
     * This might be used to update the status or add address information later.
     *
     * @param event The event with updated information
     */
    @Update
    suspend fun updateEvent(event: AccidentEvent)
    
    /**
     * Delete an accident event.
     *
     * @param event The event to delete
     */
    @Delete
    suspend fun deleteEvent(event: AccidentEvent)
    
    /**
     * Delete an event by ID.
     *
     * @param eventId The ID of the event to delete
     */
    @Query("DELETE FROM accident_events WHERE id = :eventId")
    suspend fun deleteEventById(eventId: Long)
    
    /**
     * Delete all accident events.
     * Useful for clearing test data or resetting the app.
     */
    @Query("DELETE FROM accident_events")
    suspend fun deleteAllEvents()
    
    /**
     * Get the count of all accident events.
     *
     * @return Flow emitting the total number of events
     */
    @Query("SELECT COUNT(*) FROM accident_events")
    fun getEventCount(): Flow<Int>
}
