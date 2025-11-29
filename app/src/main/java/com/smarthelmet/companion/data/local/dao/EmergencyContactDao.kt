package com.smarthelmet.companion.data.local.dao

import androidx.room.*
import com.smarthelmet.companion.data.local.entity.EmergencyContact
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for emergency contacts.
 * 
 * Provides methods to perform CRUD operations on emergency contacts.
 * All query methods return Flow for reactive updates, meaning the UI
 * will automatically update when data changes.
 */
@Dao
interface EmergencyContactDao {
    
    /**
     * Get all emergency contacts as a Flow.
     * The Flow will emit a new list whenever contacts are added, updated, or deleted.
     *
     * @return Flow emitting list of all contacts, ordered by creation date (newest first)
     */
    @Query("SELECT * FROM emergency_contacts ORDER BY createdAt DESC")
    fun getAllContacts(): Flow<List<EmergencyContact>>
    
    /**
     * Get a specific contact by ID.
     *
     * @param contactId The ID of the contact to retrieve
     * @return Flow emitting the contact, or null if not found
     */
    @Query("SELECT * FROM emergency_contacts WHERE id = :contactId")
    fun getContactById(contactId: Long): Flow<EmergencyContact?>
    
    /**
     * Get the primary emergency contact (fallback for offline alerts).
     * Only one contact should be marked as primary at any time.
     *
     * @return Flow emitting the primary contact, or null if none is set
     */
    @Query("SELECT * FROM emergency_contacts WHERE isPrimary = 1 LIMIT 1")
    fun getPrimaryContact(): Flow<EmergencyContact?>
    
    /**
     * Insert a new emergency contact.
     *
     * @param contact The contact to insert
     * @return The ID of the newly inserted contact
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContact): Long
    
    /**
     * Update an existing emergency contact.
     *
     * @param contact The contact with updated information
     */
    @Update
    suspend fun updateContact(contact: EmergencyContact)
    
    /**
     * Delete an emergency contact.
     *
     * @param contact The contact to delete
     */
    @Delete
    suspend fun deleteContact(contact: EmergencyContact)
    
    /**
     * Delete a contact by ID.
     *
     * @param contactId The ID of the contact to delete
     */
    @Query("DELETE FROM emergency_contacts WHERE id = :contactId")
    suspend fun deleteContactById(contactId: Long)
    
    /**
     * Clear the primary flag from all contacts.
     * This is used before setting a new primary contact to ensure only one is primary.
     */
    @Query("UPDATE emergency_contacts SET isPrimary = 0")
    suspend fun clearAllPrimaryFlags()
    
    /**
     * Set a specific contact as primary.
     * Should be called after clearAllPrimaryFlags() to ensure only one primary contact.
     *
     * @param contactId The ID of the contact to set as primary
     */
    @Query("UPDATE emergency_contacts SET isPrimary = 1 WHERE id = :contactId")
    suspend fun setPrimaryContact(contactId: Long)
}
