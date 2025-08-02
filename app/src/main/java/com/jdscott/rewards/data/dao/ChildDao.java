/**
 * Data Access Object (DAO) for Child Entity
 * 
 * This interface defines database operations for the Child entity.
 * It provides methods for inserting new child accounts, querying by name or ID,
 * and retrieving all children for admin management.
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

import com.jdscott.rewards.data.entity.Child;

import java.util.List;

/**
 * Data Access Object interface for Child entity operations.
 * Provides methods for CRUD operations on child accounts.
 */
@Dao
public interface ChildDao {
    
    /**
     * Inserts a new child account into the database.
     * 
     * @param child The child entity to insert
     */
    @Insert
    void insert(Child child);

    /**
     * Retrieves a child account by name.
     * Used for authentication during child login.
     * 
     * @param name The child's name to search for
     * @return The child account if found, null otherwise
     */
    @Query("SELECT * FROM children WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    Child getChildByName(String name);

    /**
     * Retrieves all child accounts as LiveData.
     * Provides reactive updates when child data changes.
     * Used by admin dashboard to display all children.
     * 
     * @return LiveData containing all child accounts
     */
    @Query("SELECT * FROM children")
    LiveData<List<Child>> getAllChildren();

    /**
     * Retrieves all child accounts synchronously.
     * Used for immediate data access in background threads.
     * 
     * @return List containing all child accounts
     */
    @Query("SELECT * FROM children")
    List<Child> getAllChildrenSync();

    /**
     * Retrieves a child account by unique ID.
     * Used for direct child lookup when ID is known.
     * 
     * @param id The child's unique ID
     * @return The child account if found, null otherwise
     */
    @Query("SELECT * FROM children WHERE id = :id")
    Child getChildById(int id);

    /**
     * Gets the count of all children in the database.
     * Used for debugging purposes.
     * 
     * @return The total number of children
     */
    @Query("SELECT COUNT(*) FROM children")
    int getChildCount();

    /**
     * Deletes a child account from the database.
     * Used by admin to remove child accounts.
     * 
     * @param child The child account to delete
     */
    @Query("DELETE FROM children WHERE id = :childId")
    void deleteChild(int childId);
} 