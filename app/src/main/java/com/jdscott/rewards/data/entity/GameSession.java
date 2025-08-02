/**
 * Game Session Entity for Children's Rewards App
 * 
 * This entity represents a completed game session for a child.
 * It tracks detailed information about each game played including the game type,
 * difficulty level, performance metrics, and timing information.
 * 
 * The entity is mapped to the "game_sessions" table in the Room database and includes
 * fields for session identification, child reference, game details, performance data,
 * and start/end timestamps.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a completed game session.
 * Maps to the "game_sessions" table in the Room database.
 */
@Entity(tableName = "game_sessions")
public class GameSession {
    
    /** Unique identifier for the game session (auto-generated) */
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    /** Foreign key reference to the child who played this game */
    private int childId;
    
    /** Type of game played: MATHS, SPELLINGS, MAZE, SHOOTER, or HANGMAN */
    private String gameType; // MATHS, SPELLINGS, MAZE, SHOOTER, HANGMAN
    
    /** Difficulty level of the game: BEGINNER, MEDIUM, or HARD */
    private String difficulty; // BEGINNER, MEDIUM, HARD
    
    /** Number of correct answers/actions in this session */
    private int correct;
    
    /** Total number of questions/actions in this session */
    private int total;
    
    /** Timestamp when the game session started (milliseconds since epoch) */
    private long startedAt;
    
    /** Timestamp when the game session ended (milliseconds since epoch) */
    private long endedAt;

    /**
     * Constructor for creating a new GameSession entry.
     * Automatically sets both start and end timestamps to the current time.
     * 
     * @param childId The ID of the child who played this game
     * @param gameType The type of game played
     * @param difficulty The difficulty level of the game
     * @param correct The number of correct answers/actions
     * @param total The total number of questions/actions
     */
    public GameSession(int childId, String gameType, String difficulty, int correct, int total) {
        this.childId = childId;
        this.gameType = gameType;
        this.difficulty = difficulty;
        this.correct = correct;
        this.total = total;
        this.startedAt = System.currentTimeMillis();
        this.endedAt = System.currentTimeMillis();
    }

    // ==================== GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier for this game session.
     * 
     * @return The game session's unique ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this game session.
     * This is typically called by Room when inserting the entity.
     * 
     * @param id The unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the child ID associated with this game session.
     * 
     * @return The child's unique ID
     */
    public int getChildId() {
        return childId;
    }

    /**
     * Sets the child ID associated with this game session.
     * 
     * @param childId The child's unique ID to set
     */
    public void setChildId(int childId) {
        this.childId = childId;
    }

    /**
     * Gets the type of game played in this session.
     * 
     * @return The game type (MATHS, SPELLINGS, MAZE, SHOOTER, or HANGMAN)
     */
    public String getGameType() {
        return gameType;
    }

    /**
     * Sets the type of game played in this session.
     * 
     * @param gameType The game type to set
     */
    public void setGameType(String gameType) {
        this.gameType = gameType;
    }

    /**
     * Gets the difficulty level of the game played.
     * 
     * @return The difficulty level (BEGINNER, MEDIUM, or HARD)
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Sets the difficulty level of the game played.
     * 
     * @param difficulty The difficulty level to set
     */
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    /**
     * Gets the number of correct answers/actions in this session.
     * 
     * @return The number of correct answers/actions
     */
    public int getCorrect() {
        return correct;
    }

    /**
     * Sets the number of correct answers/actions in this session.
     * 
     * @param correct The number of correct answers/actions to set
     */
    public void setCorrect(int correct) {
        this.correct = correct;
    }

    /**
     * Gets the total number of questions/actions in this session.
     * 
     * @return The total number of questions/actions
     */
    public int getTotal() {
        return total;
    }

    /**
     * Sets the total number of questions/actions in this session.
     * 
     * @param total The total number of questions/actions to set
     */
    public void setTotal(int total) {
        this.total = total;
    }

    /**
     * Gets the timestamp when the game session started.
     * 
     * @return The start timestamp in milliseconds since epoch
     */
    public long getStartedAt() {
        return startedAt;
    }

    /**
     * Sets the timestamp when the game session started.
     * 
     * @param startedAt The start timestamp in milliseconds since epoch
     */
    public void setStartedAt(long startedAt) {
        this.startedAt = startedAt;
    }

    /**
     * Gets the timestamp when the game session ended.
     * 
     * @return The end timestamp in milliseconds since epoch
     */
    public long getEndedAt() {
        return endedAt;
    }

    /**
     * Sets the timestamp when the game session ended.
     * 
     * @param endedAt The end timestamp in milliseconds since epoch
     */
    public void setEndedAt(long endedAt) {
        this.endedAt = endedAt;
    }
} 