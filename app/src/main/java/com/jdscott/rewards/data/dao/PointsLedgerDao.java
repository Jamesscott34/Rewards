/**
 * Data Access Object (DAO) for PointsLedger Entity
 * 
 * This interface defines database operations for the PointsLedger entity.
 * It provides methods for inserting new ledger entries, querying transaction history,
 * calculating total points, and retrieving specific redemption types.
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

import com.jdscott.rewards.data.entity.PointsLedger;

import java.util.List;

/**
 * Data Access Object interface for PointsLedger entity operations.
 * Provides methods for CRUD operations on points transactions.
 */
@Dao
public interface PointsLedgerDao {
    
    /**
     * Inserts a new points ledger entry into the database.
     * 
     * @param pointsLedger The ledger entry to insert
     */
    @Insert
    void insert(PointsLedger pointsLedger);

    /**
     * Retrieves all ledger entries for a specific child.
     * Returns entries ordered by timestamp (most recent first).
     * 
     * @param childId The ID of the child whose ledger to retrieve
     * @return LiveData containing all ledger entries for the child
     */
    @Query("SELECT * FROM points_ledger WHERE childId = :childId ORDER BY timestamp DESC")
    LiveData<List<PointsLedger>> getLedgerForChild(int childId);

    /**
     * Calculates the total points balance for a specific child.
     * Sums all EARN transactions and subtracts all redemption transactions.
     * 
     * @param childId The ID of the child whose points to calculate
     * @return The total points balance (can be negative if over-redeemed)
     */
    @Query("SELECT COALESCE(SUM(CASE WHEN type = 'EARN' THEN amount ELSE -amount END), 0) FROM points_ledger WHERE childId = :childId")
    int getTotalPointsForChild(int childId);

    /**
     * Retrieves all cash redemption transactions for a specific child.
     * Used for tracking weekly cash redemption limits.
     * 
     * @param childId The ID of the child whose cash redemptions to retrieve
     * @return LiveData containing all cash redemption entries for the child
     */
    @Query("SELECT * FROM points_ledger WHERE childId = :childId AND type = 'CASH_REDEEM' ORDER BY timestamp DESC")
    LiveData<List<PointsLedger>> getCashRedemptionsForChild(int childId);

    /**
     * Retrieves all toy redemption transactions for a specific child.
     * Used for displaying toy redemption history.
     * 
     * @param childId The ID of the child whose toy redemptions to retrieve
     * @return LiveData containing all toy redemption entries for the child
     */
    @Query("SELECT * FROM points_ledger WHERE childId = :childId AND type = 'TOY_REDEEM' ORDER BY timestamp DESC")
    LiveData<List<PointsLedger>> getToyRedemptionsForChild(int childId);
} 