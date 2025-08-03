/**
 * Dictionary Word DAO for Children's Rewards App
 * 
 * This DAO provides data access methods for dictionary words that children
 * can ask parents to add to the custom dictionary.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.jdscott.rewards.data.entity.DictionaryWord;

import java.util.List;

/**
 * Data Access Object for dictionary words.
 * Provides methods for inserting, updating, deleting, and querying dictionary words.
 */
@Dao
public interface DictionaryWordDao {
    
    /**
     * Inserts a new dictionary word.
     * 
     * @param word The dictionary word to insert
     * @return The row ID of the inserted word
     */
    @Insert
    long insert(DictionaryWord word);
    
    /**
     * Updates an existing dictionary word.
     * 
     * @param word The dictionary word to update
     */
    @Update
    void update(DictionaryWord word);
    
    /**
     * Deletes a dictionary word.
     * 
     * @param word The dictionary word to delete
     */
    @Delete
    void delete(DictionaryWord word);
    
    /**
     * Gets all dictionary words.
     * 
     * @return List of all dictionary words
     */
    @Query("SELECT * FROM dictionary_words ORDER BY timestamp DESC")
    List<DictionaryWord> getAllWords();
    
    /**
     * Gets all dictionary words for a specific child.
     * 
     * @param childId The child ID
     * @return List of dictionary words for the child
     */
    @Query("SELECT * FROM dictionary_words WHERE childId = :childId ORDER BY timestamp DESC")
    List<DictionaryWord> getWordsByChild(int childId);
    
    /**
     * Gets all pending dictionary words (not yet approved/rejected by parent).
     * 
     * @return List of pending dictionary words
     */
    @Query("SELECT * FROM dictionary_words WHERE isCorrect IS NULL ORDER BY timestamp DESC")
    List<DictionaryWord> getPendingWords();
    
    /**
     * Gets all approved dictionary words (marked as correct by parent).
     * 
     * @return List of approved dictionary words
     */
    @Query("SELECT * FROM dictionary_words WHERE isCorrect = 1 ORDER BY timestamp DESC")
    List<DictionaryWord> getApprovedWords();
    
    /**
     * Gets all rejected dictionary words (marked as incorrect by parent).
     * 
     * @return List of rejected dictionary words
     */
    @Query("SELECT * FROM dictionary_words WHERE isCorrect = 0 ORDER BY timestamp DESC")
    List<DictionaryWord> getRejectedWords();
    
    /**
     * Checks if a word exists in the dictionary (approved words only).
     * 
     * @param word The word to check
     * @return true if the word exists and is approved, false otherwise
     */
    @Query("SELECT COUNT(*) FROM dictionary_words WHERE word = :word AND isCorrect = 1")
    int wordExists(String word);
    
    /**
     * Gets a dictionary word by its ID.
     * 
     * @param id The word ID
     * @return The dictionary word, or null if not found
     */
    @Query("SELECT * FROM dictionary_words WHERE id = :id")
    DictionaryWord getWordById(int id);
    
    /**
     * Updates the approval status of a dictionary word.
     * 
     * @param id The word ID
     * @param isCorrect true if correct, false if incorrect
     */
    @Query("UPDATE dictionary_words SET isCorrect = :isCorrect WHERE id = :id")
    void updateApprovalStatus(int id, boolean isCorrect);
    
    /**
     * Deletes all dictionary words for a specific child.
     * 
     * @param childId The child ID
     */
    @Query("DELETE FROM dictionary_words WHERE childId = :childId")
    void deleteWordsByChild(int childId);
} 