package com.smarthelmet.companion.data.repository

import com.smarthelmet.companion.data.local.dao.EmergencyContactDao
import com.smarthelmet.companion.data.local.entity.EmergencyContact
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing emergency contacts.
 * 
 * This repository acts as a single source of truth for emergency contact data.
 * It abstracts the data source (Room database) from the rest of the app,
 * making it easy to add additional data sources (e.g., cloud sync) later.
 * 
 * **Architecture Pattern:**
 * - ViewModels depend on this repository interface
 * - The repository depends on DAOs (data layer)
 * - This separation allows for easy testing and flexibility
 */
interface ContactsRepository {
    /**
     * Get all emergency contacts as a Flow.
     */
    fun getAllContacts(): Flow<List<EmergencyContact>>
    
    /**
     * Get a specific contact by ID.
     */
    fun getContactById(contactId: Long): Flow<EmergencyContact?>
    
    /**
     * Get the primary emergency contact.
     */
    fun getPrimaryContact(): Flow<EmergencyContact?>
    
    /**
     * Add a new emergency contact.
     * @return The ID of the newly added contact
     */
    suspend fun addContact(contact: EmergencyContact): Long
    
    /**
     * Update an existing emergency contact.
     */
    suspend fun updateContact(contact: EmergencyContact)
    
    /**
     * Delete an emergency contact.
     */
    suspend fun deleteContact(contact: EmergencyContact)
    
    /**
     * Set a contact as the primary emergency contact.
     * This will clear the primary flag from all other contacts.
     */
    suspend fun setPrimaryContact(contactId: Long)
}

/**
 * Implementation of ContactsRepository using Room database.
 */
@Singleton
class ContactsRepositoryImpl @Inject constructor(
    private val contactDao: EmergencyContactDao
) : ContactsRepository {
    
    override fun getAllContacts(): Flow<List<EmergencyContact>> {
        return contactDao.getAllContacts()
    }
    
    override fun getContactById(contactId: Long): Flow<EmergencyContact?> {
        return contactDao.getContactById(contactId)
    }
    
    override fun getPrimaryContact(): Flow<EmergencyContact?> {
        return contactDao.getPrimaryContact()
    }
    
    override suspend fun addContact(contact: EmergencyContact): Long {
        return contactDao.insertContact(contact)
    }
    
    override suspend fun updateContact(contact: EmergencyContact) {
        contactDao.updateContact(contact)
    }
    
    override suspend fun deleteContact(contact: EmergencyContact) {
        contactDao.deleteContact(contact)
    }
    
    override suspend fun setPrimaryContact(contactId: Long) {
        // First, clear all primary flags to ensure only one primary contact
        contactDao.clearAllPrimaryFlags()
        // Then set the specified contact as primary
        contactDao.setPrimaryContact(contactId)
    }
}
