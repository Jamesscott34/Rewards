/**
 * Child Entity for Children's Rewards App
 * 
 * This entity represents a child account in the application.
 * Children can play educational games, earn points, and redeem rewards.
 * Each child has their own points balance and redemption history.
 * 
 * The entity is mapped to the "children" table in the Room database and includes
 * fields for unique identification, display name, and securely hashed password.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a child account.
 * Maps to the "children" table in the Room database.
 */
@Entity(tableName = "children")
public class Child {
    
    /** Unique identifier for the child account (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** Display name for the child (used for identification) */
    private String name;
    
    /** SHA-256 hashed password for secure authentication */
    private String passwordHash;

    /**
     * Constructor for creating a new Child entity.
     * 
     * @param name The child's display name
     * @param passwordHash The SHA-256 hashed password
     */
    public Child(String name, String passwordHash) {
        this.name = name;
        this.passwordHash = passwordHash;
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this child account.
     * 
     * @return The child's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this child account.
     * This is typically called by Room when inserting the entity.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the display name for this child account.
     * 
     * @return The child's display name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the display name for this child account.
     * 
     * @param name The display name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the hashed password for this child account.
     * 
     * @return The SHA-256 hashed password
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the hashed password for this child account.
     * 
     * @param passwordHash The SHA-256 hashed password to set
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
} 