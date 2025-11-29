package com.smarthelmet.companion.di

import com.smarthelmet.companion.data.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds repository interfaces to their implementations.
 * 
 * This module uses @Binds instead of @Provides because we're just mapping
 * an interface to its implementation (no complex logic needed).
 * 
 * **Why Use Interfaces for Repositories?**
 * 1. **Testability**: Easy to create fake/mock implementations for testing
 * 2. **Flexibility**: Can swap implementations without changing dependent code
 * 3. **Dependency Inversion**: High-level code depends on abstractions, not concrete classes
 * 
 * **Example:**
 * A ViewModel depends on ContactsRepository (interface), not ContactsRepositoryImpl.
 * This means we can test the ViewModel with a FakeContactsRepository that doesn't
 * touch the database.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    /**
     * Binds ContactsRepository interface to its implementation.
     * 
     * Hilt will inject ContactsRepositoryImpl whenever ContactsRepository is requested.
     */
    @Binds
    @Singleton
    abstract fun bindContactsRepository(
        impl: ContactsRepositoryImpl
    ): ContactsRepository
    
    /**
     * Binds AccidentLogsRepository interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindAccidentLogsRepository(
        impl: AccidentLogsRepositoryImpl
    ): AccidentLogsRepository
    
    /**
     * Binds HelmetStatusRepository interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindHelmetStatusRepository(
        impl: HelmetStatusRepositoryImpl
    ): HelmetStatusRepository
    
    /**
     * Binds SettingsRepository interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository
}
