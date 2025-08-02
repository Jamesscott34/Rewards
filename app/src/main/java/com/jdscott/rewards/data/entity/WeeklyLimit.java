/**
 * Weekly Limit Entity for Children's Rewards App
 * 
 * This entity tracks the weekly cash redemption limits for each child.
 * It enforces the €5 per week maximum cash redemption rule by tracking
 * the total amount redeemed in cents for each week.
 * 
 * The entity is mapped to the "weekly_limits" table in the Room database and includes
 * fields for unique identification, child reference, week start time, and total redeemed amount.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a weekly cash redemption limit for a child.
 * Maps to the "weekly_limits" table in the Room database.
 */
@Entity(tableName = "weekly_limits")
public class WeeklyLimit {
    
    /** Unique identifier for the weekly limit entry (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** Foreign key reference to the child who owns this weekly limit */
    private int childId;
    
    /** Start of the week in milliseconds since epoch (typically Monday 00:00) */
    private long weekStartEpoch;
    
    /** Total amount redeemed in cents for this week (stored as cents to avoid floating point issues) */
    private int totalRedeemedCents; // Store in cents to avoid floating point issues

    /**
     * Constructor for creating a new WeeklyLimit entry.
     * 
     * @param childId The ID of the child who owns this weekly limit
     * @param weekStartEpoch The start of the week in milliseconds since epoch
     * @param totalRedeemedCents The total amount redeemed in cents for this week
     */
    public WeeklyLimit(int childId, long weekStartEpoch, int totalRedeemedCents) {
        this.childId = childId;
        this.weekStartEpoch = weekStartEpoch;
        this.totalRedeemedCents = totalRedeemedCents;
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this weekly limit entry.
     * 
     * @return The weekly limit entry's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this weekly limit entry.
     * This is typically called by Room when inserting the entity.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the child ID associated with this weekly limit.
     * 
     * @return The child's unique ID
     */
    public int getChildId() {
        return childId;
    }

    /**
     * Sets the child ID associated with this weekly limit.
     * 
     * @param childId The child's unique ID to set
     */
    public void setChildId(int childId) {
        this.childId = childId;
    }

    /**
     * Gets the start of the week in milliseconds since epoch.
     * 
     * @return The week start timestamp
     */
    public long getWeekStartEpoch() {
        return weekStartEpoch;
    }

    /**
     * Sets the start of the week in milliseconds since epoch.
     * 
     * @param weekStartEpoch The week start timestamp to set
     */
    public void setWeekStartEpoch(long weekStartEpoch) {
        this.weekStartEpoch = weekStartEpoch;
    }

    /**
     * Gets the total amount redeemed in cents for this week.
     * 
     * @return The total redeemed amount in cents
     */
    public int getTotalRedeemedCents() {
        return totalRedeemedCents;
    }

    /**
     * Sets the total amount redeemed in cents for this week.
     * 
     * @param totalRedeemedCents The total redeemed amount in cents to set
     */
    public void setTotalRedeemedCents(int totalRedeemedCents) {
        this.totalRedeemedCents = totalRedeemedCents;
    }
} 