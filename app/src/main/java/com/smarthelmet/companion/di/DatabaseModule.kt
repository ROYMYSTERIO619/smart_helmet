package com.smarthelmet.companion.di

import android.content.Context
import androidx.room.Room
import com.smarthelmet.companion.data.local.dao.*
import com.smarthelmet.companion.data.local.database.SmartHelmetDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides database-related dependencies.
 * 
 * This module is installed in the SingletonComponent, meaning all provided
 * dependencies will be singletons (one instance per app process).
 * 
 * **What This Module Provides:**
 * - SmartHelmetDatabase instance
 * - All DAO instances (EmergencyContactDao, AccidentEventDao, etc.)
 * 
 * **How Hilt Works:**
 * 1. When a class (e.g., ViewModel) needs a dependency (e.g., ContactsRepository)
 * 2. Hilt looks for a @Provides method that returns that type
 * 3. If that method has parameters, Hilt recursively provides those too
 * 4. The dependency graph is built at compile time for type safety
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * Provides the Room database instance.
     * 
     * The database is created using Room.databaseBuilder with:
     * - Application context (to avoid memory leaks)
     * - Database class (SmartHelmetDatabase)
     * - Database name
     * 
     * **Migration Strategy:**
     * Currently using fallbackToDestructiveMigration() for development.
     * In production, you should:
     * 1. Remove fallbackToDestructiveMigration()
     * 2. Add proper Migration objects for schema changes
     * 3. Test migrations thoroughly to avoid data loss
     * 
     * Example migration:
     * ```
     * val MIGRATION_1_2 = object : Migration(1, 2) {
     *     override fun migrate(database: SupportSQLiteDatabase) {
     *         database.execSQL("ALTER TABLE emergency_contacts ADD COLUMN email TEXT")
     *     }
     * }
     * ```
     * Then add: .addMigrations(MIGRATION_1_2)
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SmartHelmetDatabase {
        return Room.databaseBuilder(
            context,
            SmartHelmetDatabase::class.java,
            SmartHelmetDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // For development only!
            .build()
    }
    
    /**
     * Provides the EmergencyContactDao.
     * Hilt will automatically call provideDatabase() to get the database instance.
     */
    @Provides
    @Singleton
    fun provideEmergencyContactDao(database: SmartHelmetDatabase): EmergencyContactDao {
        return database.emergencyContactDao()
    }
    
    /**
     * Provides the AccidentEventDao.
     */
    @Provides
    @Singleton
    fun provideAccidentEventDao(database: SmartHelmetDatabase): AccidentEventDao {
        return database.accidentEventDao()
    }
    
    /**
     * Provides the HelmetStatusDao.
     */
    @Provides
    @Singleton
    fun provideHelmetStatusDao(database: SmartHelmetDatabase): HelmetStatusDao {
        return database.helmetStatusDao()
    }
    
    /**
     * Provides the AppSettingsDao.
     */
    @Provides
    @Singleton
    fun provideAppSettingsDao(database: SmartHelmetDatabase): AppSettingsDao {
        return database.appSettingsDao()
    }
}
