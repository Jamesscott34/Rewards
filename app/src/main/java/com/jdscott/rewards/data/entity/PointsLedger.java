/**
 * Points Ledger Entity for Children's Rewards App
 * 
 * This entity represents a transaction in the points system for a child.
 * It tracks all points earned from games and points redeemed for rewards.
 * Each entry provides a complete audit trail of the child's points activity.
 * 
 * The entity is mapped to the "points_ledger" table in the Room database and includes
 * fields for transaction identification, child reference, transaction type, amount,
 * timestamp, and descriptive notes.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a points transaction in the ledger.
 * Maps to the "points_ledger" table in the Room database.
 */
@Entity(tableName = "points_ledger")
public class PointsLedger {
    
    /** Unique identifier for the ledger entry (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** Foreign key reference to the child who owns this transaction */
    private int childId;
    
    /** Type of transaction: EARN, CASH_REDEEM, or TOY_REDEEM */
    private String type; // EARN, CASH_REDEEM, TOY_REDEEM
    
    /** Number of points involved in this transaction (positive for earnings, negative for redemptions) */
    private int amount;
    
    /** Timestamp when this transaction occurred (milliseconds since epoch) */
    private long timestamp;
    
    /** Descriptive notes about the transaction (e.g., "Maths game - 10 correct answers") */
    private String notes;

    /**
     * Constructor for creating a new PointsLedger entry.
     * Automatically sets the timestamp to the current time.
     * 
     * @param childId The ID of the child who owns this transaction
     * @param type The type of transaction (EARN, CASH_REDEEM, TOY_REDEEM)
     * @param amount The number of points (positive for earnings, negative for redemptions)
     * @param notes Descriptive notes about the transaction
     */
    public PointsLedger(int childId, String type, int amount, String notes) {
        this.childId = childId;
        this.type = type;
        this.amount = amount;
        this.timestamp = System.currentTimeMillis();
        this.notes = notes;
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this ledger entry.
     * 
     * @return The ledger entry's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this ledger entry.
     * This is typically called by Room when inserting the entity.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the child ID associated with this transaction.
     * 
     * @return The child's unique ID
     */
    public int getChildId() {
        return childId;
    }

    /**
     * Sets the child ID associated with this transaction.
     * 
     * @param childId The child's unique ID to set
     */
    public void setChildId(int childId) {
        this.childId = childId;
    }

    /**
     * Gets the type of this transaction.
     * 
     * @return The transaction type (EARN, CASH_REDEEM, or TOY_REDEEM)
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type of this transaction.
     * 
     * @param type The transaction type to set
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Gets the amount of points involved in this transaction.
     * 
     * @return The number of points (positive for earnings, negative for redemptions)
     */
    public int getAmount() {
        return amount;
    }

    /**
     * Sets the amount of points involved in this transaction.
     * 
     * @param amount The number of points to set
     */
    public void setAmount(int amount) {
        this.amount = amount;
    }

    /**
     * Gets the timestamp when this transaction occurred.
     * 
     * @return The timestamp in milliseconds since epoch
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp when this transaction occurred.
     * 
     * @param timestamp The timestamp in milliseconds since epoch
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the descriptive notes for this transaction.
     * 
     * @return The transaction notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the descriptive notes for this transaction.
     * 
     * @param notes The transaction notes to set
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }
} 