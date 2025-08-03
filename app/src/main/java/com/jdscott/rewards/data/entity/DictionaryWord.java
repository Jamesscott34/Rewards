/**
 * Dictionary Word Entity for Children's Rewards App
 * 
 * This entity represents a word in the custom dictionary that children can ask
 * parents to add. Words can be marked as correct or incorrect by parents.
 * 
 * The entity is mapped to the "dictionary_words" table in the Room database.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a dictionary word.
 * Maps to the "dictionary_words" table in the Room database.
 */
@Entity(tableName = "dictionary_words")
public class DictionaryWord {
    
    /** Unique identifier for the dictionary word (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** The word itself */
    private String word;
    
    /** Child ID who requested this word */
    private int childId;
    
    /** Whether the word is marked as correct by parent (null = pending) */
    private Boolean isCorrect;
    
    /** Timestamp when the word was requested */
    private long timestamp;

    /**
     * Constructor for creating a new DictionaryWord entity.
     * 
     * @param word The word to add to dictionary
     * @param childId The ID of the child who requested this word
     */
    public DictionaryWord(String word, int childId) {
        this.word = word;
        this.childId = childId;
        this.isCorrect = null; // Pending parent approval
        this.timestamp = System.currentTimeMillis();
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this dictionary word.
     * 
     * @return The word's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this dictionary word.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the word itself.
     * 
     * @return The word
     */
    public String getWord() {
        return word;
    }

    /**
     * Sets the word.
     * 
     * @param word The word to set
     */
    public void setWord(String word) {
        this.word = word;
    }

    /**
     * Gets the child ID who requested this word.
     * 
     * @return The child ID
     */
    public int getChildId() {
        return childId;
    }

    /**
     * Sets the child ID who requested this word.
     * 
     * @param childId The child ID to set
     */
    public void setChildId(int childId) {
        this.childId = childId;
    }

    /**
     * Gets whether the word is marked as correct by parent.
     * 
     * @return true if correct, false if incorrect, null if pending
     */
    public Boolean getIsCorrect() {
        return isCorrect;
    }

    /**
     * Sets whether the word is marked as correct by parent.
     * 
     * @param isCorrect true if correct, false if incorrect, null if pending
     */
    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    /**
     * Gets the timestamp when the word was requested.
     * 
     * @return The timestamp in milliseconds
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp when the word was requested.
     * 
     * @param timestamp The timestamp in milliseconds
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
} 