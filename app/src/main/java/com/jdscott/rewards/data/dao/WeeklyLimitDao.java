/**
 * Data Access Object (DAO) for WeeklyLimit Entity
 * 
 * This interface defines database operations for the WeeklyLimit entity.
 * It provides methods for inserting new weekly limits, updating existing limits,
 * and querying weekly limit data for cash redemption tracking.
 * 
 * The DAO uses Room annotations to generate SQL queries and provides
 * both synchronous and asynchronous (LiveData) access patterns.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.jdscott.rewards.data.entity.WeeklyLimit;

import java.util.List;

/**
 * Data Access Object interface for WeeklyLimit entity operations.
 * Provides methods for CRUD operations on weekly cash redemption limits.
 */
@Dao
public interface WeeklyLimitDao {
    
    /**
     * Inserts a new weekly limit entry into the database.
     * 
     * @param weeklyLimit The weekly limit entry to insert
     */
    @Insert
    void insert(WeeklyLimit weeklyLimit);

    /**
     * Updates an existing weekly limit entry in the database.
     * Used when a child redeems cash and the weekly total needs to be updated.
     * 
     * @param weeklyLimit The weekly limit entry to update
     */
    @Update
    void update(WeeklyLimit weeklyLimit);

    /**
     * Retrieves a specific weekly limit for a child and week.
     * Used to check current weekly cash redemption status.
     * 
     * @param childId The ID of the child
     * @param weekStartEpoch The start of the week in milliseconds since epoch
     * @return The weekly limit entry if found, null otherwise
     */
    @Query("SELECT * FROM weekly_limits WHERE childId = :childId AND weekStartEpoch = :weekStartEpoch LIMIT 1")
    WeeklyLimit getWeeklyLimit(int childId, long weekStartEpoch);

    /**
     * Retrieves all weekly limits for a specific child.
     * Returns entries ordered by week start (most recent first).
     * 
     * @param childId The ID of the child whose weekly limits to retrieve
     * @return LiveData containing all weekly limit entries for the child
     */
    @Query("SELECT * FROM weekly_limits WHERE childId = :childId ORDER BY weekStartEpoch DESC")
    LiveData<List<WeeklyLimit>> getWeeklyLimitsForChild(int childId);
} 