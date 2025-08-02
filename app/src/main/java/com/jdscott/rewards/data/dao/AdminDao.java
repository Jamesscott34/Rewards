/**
 * Data Access Object (DAO) for Admin Entity
 * 
 * This interface defines database operations for the Admin entity.
 * It provides methods for inserting new admin accounts, querying by username,
 * retrieving all admins, and counting admin accounts.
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

import com.jdscott.rewards.data.entity.Admin;

import java.util.List;

/**
 * Data Access Object interface for Admin entity operations.
 * Provides methods for CRUD operations on admin accounts.
 */
@Dao
public interface AdminDao {
    
    /**
     * Inserts a new admin account into the database.
     * 
     * @param admin The admin entity to insert
     */
    @Insert
    void insert(Admin admin);

    /**
     * Retrieves an admin account by username.
     * Used for authentication during login.
     * 
     * @param username The username to search for
     * @return The admin account if found, null otherwise
     */
    @Query("SELECT * FROM admins WHERE username = :username LIMIT 1")
    Admin getAdminByUsername(String username);

    /**
     * Retrieves all admin accounts as LiveData.
     * Provides reactive updates when admin data changes.
     * 
     * @return LiveData containing all admin accounts
     */
    @Query("SELECT * FROM admins")
    LiveData<List<Admin>> getAllAdmins();

    /**
     * Retrieves all admin accounts synchronously.
     * Used for checking if admin accounts exist.
     * 
     * @return List containing all admin accounts
     */
    @Query("SELECT * FROM admins")
    List<Admin> getAllAdminsSync();

    /**
     * Counts the total number of admin accounts in the database.
     * Used to check if any admin accounts exist.
     * 
     * @return The total number of admin accounts
     */
    @Query("SELECT COUNT(*) FROM admins")
    int getAdminCount();
} 