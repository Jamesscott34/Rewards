/**
 * Admin Entity for Children's Rewards App
 * 
 * This entity represents an administrator account in the application.
 * Admins can create and manage child accounts, view points and redemption history,
 * and have full administrative privileges over the app.
 * 
 * The entity is mapped to the "admins" table in the Room database and includes
 * fields for unique identification, username, and securely hashed password.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing an administrator account.
 * Maps to the "admins" table in the Room database.
 */
@Entity(tableName = "admins")
public class Admin {
    
    /** Unique identifier for the admin account (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** Username for admin login (must be unique) */
    private String username;
    
    /** SHA-256 hashed password for secure authentication */
    private String passwordHash;

    /**
     * Constructor for creating a new Admin entity.
     * 
     * @param username The admin's username for login
     * @param passwordHash The SHA-256 hashed password
     */
    public Admin(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this admin account.
     * 
     * @return The admin's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this admin account.
     * This is typically called by Room when inserting the entity.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the username for this admin account.
     * 
     * @return The admin's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username for this admin account.
     * 
     * @param username The username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the hashed password for this admin account.
     * 
     * @return The SHA-256 hashed password
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the hashed password for this admin account.
     * 
     * @param passwordHash The SHA-256 hashed password to set
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
} 