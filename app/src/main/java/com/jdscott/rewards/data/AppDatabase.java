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

import com.jdscott.rewards.data.dao.AdminDao;
import com.jdscott.rewards.data.dao.ChildDao;
import com.jdscott.rewards.data.dao.GameSessionDao;
import com.jdscott.rewards.data.dao.PointsLedgerDao;
import com.jdscott.rewards.data.dao.WeeklyLimitDao;
import com.jdscott.rewards.data.entity.Admin;
import com.jdscott.rewards.data.entity.Child;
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
        GameSession.class      // Game session history
    },
    version = 1,              // Database schema version
    exportSchema = false       // Disable schema export for simplicity
)
public abstract class AppDatabase extends RoomDatabase {
    
    /** Singleton instance of the database */
    private static AppDatabase instance;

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
            ).build();
        }
        return instance;
    }
} 