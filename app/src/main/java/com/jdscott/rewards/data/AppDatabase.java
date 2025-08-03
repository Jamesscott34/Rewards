/**
 * Application Database for Children's Rewards App
 * 
 * This class defines the main Room database for the application.
 * It serves as the central data storage layer, managing all entities
 * and providing access to Data Access Objects (DAOs) for database operations.
 * 
 * The database uses a singleton pattern to ensure only one instance
 * exists throughout the application lifecycle. It includes all entities:
 * Admin, Child, PointsLedger, WeeklyLimit, and GameSession.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.jdscott.rewards.data.dao.AdminDao;
import com.jdscott.rewards.data.dao.ChildDao;
import com.jdscott.rewards.data.dao.DictionaryWordDao;
import com.jdscott.rewards.data.dao.GameSessionDao;
import com.jdscott.rewards.data.dao.PointsLedgerDao;
import com.jdscott.rewards.data.dao.WeeklyLimitDao;
import com.jdscott.rewards.data.entity.Admin;
import com.jdscott.rewards.data.entity.Child;
import com.jdscott.rewards.data.entity.DictionaryWord;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.data.entity.PointsLedger;
import com.jdscott.rewards.data.entity.WeeklyLimit;

/**
 * Main Room database class for the Children's Rewards App.
 * Defines all entities and provides access to DAOs for database operations.
 */
@Database(
    entities = {
        Admin.class,           // Admin account management
        Child.class,           // Child account management
        PointsLedger.class,    // Points transaction tracking
        WeeklyLimit.class,     // Weekly cash redemption limits
        GameSession.class,     // Game session history
        DictionaryWord.class   // Dictionary words for spelling game
    },
    version = 2,              // Database schema version (increased for new entity)
    exportSchema = false       // Disable schema export for simplicity
)
public abstract class AppDatabase extends RoomDatabase {
    
    /** Singleton instance of the database */
    private static AppDatabase instance;
    
    /**
     * Migration from version 1 to 2.
     * Adds the dictionary_words table for the spelling game.
     */
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Create the dictionary_words table with exact schema Room expects
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `dictionary_words` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`word` TEXT, " +
                "`childId` INTEGER NOT NULL, " +
                "`isCorrect` INTEGER, " +
                "`timestamp` INTEGER NOT NULL)"
            );
        }
    };

    // ==================== DAO ACCESS METHODS ====================
    
    /**
     * Provides access to Admin entity operations.
     * 
     * @return AdminDao for admin account management
     */
    public abstract AdminDao adminDao();
    
    /**
     * Provides access to Child entity operations.
     * 
     * @return ChildDao for child account management
     */
    public abstract ChildDao childDao();
    
    /**
     * Provides access to PointsLedger entity operations.
     * 
     * @return PointsLedgerDao for points transaction management
     */
    public abstract PointsLedgerDao pointsLedgerDao();
    
    /**
     * Provides access to WeeklyLimit entity operations.
     * 
     * @return WeeklyLimitDao for weekly cash redemption limit management
     */
    public abstract WeeklyLimitDao weeklyLimitDao();
    
    /**
     * Provides access to GameSession entity operations.
     * 
     * @return GameSessionDao for game session history management
     */
    public abstract GameSessionDao gameSessionDao();
    
    /**
     * Provides access to DictionaryWord entity operations.
     * 
     * @return DictionaryWordDao for dictionary word management
     */
    public abstract DictionaryWordDao dictionaryWordDao();

    // ==================== SINGLETON PATTERN ====================
    
    /**
     * Gets the singleton instance of the database.
     * Creates a new instance if one doesn't exist.
     * 
     * @param context The application context
     * @return The singleton database instance
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            // Build the database using Room's database builder
            instance = Room.databaseBuilder(
                context.getApplicationContext(),  // Use application context to avoid memory leaks
                AppDatabase.class,               // Database class
                "rewards_database"               // Database name
            )
            .addMigrations(MIGRATION_1_2)       // Add migration for version 1 to 2
            .fallbackToDestructiveMigration()   // Allow destructive migrations as fallback
            .build();
        }
        return instance;
    }
} 