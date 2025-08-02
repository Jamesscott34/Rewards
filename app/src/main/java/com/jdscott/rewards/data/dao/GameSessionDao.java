/**
 * Data Access Object (DAO) for GameSession Entity
 * 
 * This interface defines database operations for the GameSession entity.
 * It provides methods for inserting new game sessions, querying session history,
 * and retrieving statistics for specific games and children.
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

import com.jdscott.rewards.data.entity.GameSession;

import java.util.List;

/**
 * Data Access Object interface for GameSession entity operations.
 * Provides methods for CRUD operations on game session data.
 */
@Dao
public interface GameSessionDao {
    
    /**
     * Inserts a new game session into the database.
     * 
     * @param gameSession The game session to insert
     */
    @Insert
    void insert(GameSession gameSession);

    /**
     * Retrieves all game sessions for a specific child.
     * Returns sessions ordered by end time (most recent first).
     * 
     * @param childId The ID of the child whose sessions to retrieve
     * @return LiveData containing all game sessions for the child
     */
    @Query("SELECT * FROM game_sessions WHERE childId = :childId ORDER BY endedAt DESC")
    LiveData<List<GameSession>> getSessionsForChild(int childId);

    /**
     * Retrieves all game sessions for a specific child and game type.
     * Used for tracking progress in specific games.
     * 
     * @param childId The ID of the child
     * @param gameType The type of game (MATHS, SPELLINGS, MAZE, SHOOTER, HANGMAN)
     * @return LiveData containing all sessions for the child and game type
     */
    @Query("SELECT * FROM game_sessions WHERE childId = :childId AND gameType = :gameType ORDER BY endedAt DESC")
    LiveData<List<GameSession>> getSessionsForChildAndGame(int childId, String gameType);

    /**
     * Counts the total number of sessions for a specific child and game type.
     * Used for calculating game statistics and progress tracking.
     * 
     * @param childId The ID of the child
     * @param gameType The type of game (MATHS, SPELLINGS, MAZE, SHOOTER, HANGMAN)
     * @return The total number of sessions for the child and game type
     */
    @Query("SELECT COUNT(*) FROM game_sessions WHERE childId = :childId AND gameType = :gameType")
    int getSessionCountForChildAndGame(int childId, String gameType);
} 