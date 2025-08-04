/**
 * Constants for Children's Rewards App
 * 
 * This class contains all application-wide constants used throughout the app.
 * These constants define game types, difficulty levels, scoring rules,
 * points conversion rates, and shared preferences keys.
 * 
 * Centralizing constants here ensures consistency across the application
 * and makes it easier to modify values in one place.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.core;

/**
 * Application-wide constants for configuration and consistency.
 * All constants are public static final to ensure immutability and accessibility.
 */
public class Constants {
    
    // ==================== GAME TYPES ====================
    /** Identifier for the Mathematics game */
    public static final String GAME_MATHS = "MATHS";
    /** Identifier for the Spellings game */
    public static final String GAME_SPELLINGS = "SPELLINGS";
    /** Identifier for the Maze game */
    public static final String GAME_MAZE = "MAZE";
    /** Identifier for the Shooter game */
    public static final String GAME_SHOOTER = "SHOOTER";
    /** Identifier for the Hangman game */
    public static final String GAME_HANGMAN = "HANGMAN";
    /** Identifier for the Obstacle game */
    public static final String GAME_OBSTACLE = "OBSTACLE";
    /** Identifier for the Memory Match game */
    public static final String GAME_MEMORY_MATCH = "MEMORY_MATCH";
    /** Identifier for the Math Bubble game */
    public static final String GAME_MATH_BUBBLE = "MATH_BUBBLE";
    /** Identifier for the Spelling Bee game */
    public static final String GAME_SPELLING_BEE = "SPELLING_BEE";
    /** Identifier for the Telling Time game */
    public static final String GAME_TELLING_TIME = "TELLING_TIME";
    /** Identifier for the Sorting game */
    public static final String GAME_SORTING = "SORTING";
    /** Identifier for the Platformer game */
    public static final String GAME_PLATFORMER = "PLATFORMER";
    /** Identifier for the Color Catcher game */
    public static final String GAME_COLOR_CATCHER = "COLOR_CATCHER";
    /** Identifier for the Balloon Pop game */
    public static final String GAME_BALLOON_POP = "BALLOON_POP";
    /** Identifier for the Hidden Objects game */
    public static final String GAME_HIDDEN_OBJECTS = "HIDDEN_OBJECTS";
    /** Identifier for the Drawing Pad game */
    public static final String GAME_DRAWING_PAD = "DRAWING_PAD";

    // ==================== DIFFICULTY LEVELS ====================
    /** Beginner difficulty level for games */
    public static final String DIFFICULTY_BEGINNER = "BEGINNER";
    /** Medium difficulty level for games */
    public static final String DIFFICULTY_MEDIUM = "MEDIUM";
    /** Hard difficulty level for games */
    public static final String DIFFICULTY_HARD = "HARD";

    // ==================== POINTS LEDGER TYPES ====================
    /** Points earned from playing games */
    public static final String LEDGER_TYPE_EARN = "EARN";
    /** Points redeemed for cash (limited weekly) */
    public static final String LEDGER_TYPE_CASH_REDEEM = "CASH_REDEEM";
    /** Points redeemed for toys (unlimited) */
    public static final String LEDGER_TYPE_TOY_REDEEM = "TOY_REDEEM";

    // ==================== POINTS CONVERSION RATES ====================
    /** Number of points equivalent to 1 Euro */
    public static final int POINTS_PER_EURO = 10;
    /** Maximum weekly cash redemption in Euros */
    public static final int MAX_WEEKLY_CASH_EURO = 5;
    /** Maximum weekly cash redemption in cents (for precise calculations) */
    public static final int MAX_WEEKLY_CASH_CENTS = MAX_WEEKLY_CASH_EURO * 100;

    // ==================== GAME SCORING RULES ====================
    /** Points awarded per 10 correct answers in Maths game */
    public static final int MATHS_POINTS_PER_10_CORRECT = 1;
    /** Points awarded per 10 correct answers in Spellings game */
    public static final int SPELLINGS_POINTS_PER_10_CORRECT = 1;
    /** Points awarded per level completed in Maze game */
    public static final int MAZE_POINTS_PER_LEVEL = 1;
    /** Points awarded per level completed in Shooter game */
    public static final int SHOOTER_POINTS_PER_LEVEL = 1;
    /** Points awarded per 5 words guessed in Hangman game */
    public static final int HANGMAN_POINTS_PER_5_WORDS = 1;
    /** Points awarded per level completed in Obstacle game */
    public static final int OBSTACLE_POINTS_PER_LEVEL = 1;
    /** Points awarded per 5 matches completed in Memory Match game */
    public static final int MEMORY_MATCH_POINTS_PER_5_MATCHES = 1;
    /** Points awarded per 10 bubbles popped in Math Bubble game */
    public static final int MATH_BUBBLE_POINTS_PER_10_POPS = 1;
    /** Points awarded per 10 words completed in Spelling Bee game */
    public static final int SPELLING_BEE_POINTS_PER_10_WORDS = 1;
    /** Points awarded per 5 time questions in Telling Time game */
    public static final int TELLING_TIME_POINTS_PER_5_QUESTIONS = 1;
    /** Points awarded per 5 items sorted in Sorting game */
    public static final int SORTING_POINTS_PER_5_ITEMS = 1;
    /** Points awarded per 10 coins collected in Platformer game */
    public static final int PLATFORMER_POINTS_PER_10_COINS = 1;
    /** Points awarded per 10 objects caught in Color Catcher game */
    public static final int COLOR_CATCHER_POINTS_PER_10_CATCHES = 1;
    /** Points awarded per 10 balloons popped in Balloon Pop game */
    public static final int BALLOON_POP_POINTS_PER_10_POPS = 1;
    /** Points awarded per 5 objects found in Hidden Objects game */
    public static final int HIDDEN_OBJECTS_POINTS_PER_5_FOUND = 1;
    /** Points awarded per drawing completed in Drawing Pad game */
    public static final int DRAWING_PAD_POINTS_PER_DRAWING = 1;

    // ==================== MATH OPERATIONS ====================
    /** Addition operation for Maths game */
    public static final String MATH_ADDITION = "ADDITION";
    /** Subtraction operation for Maths game */
    public static final String MATH_SUBTRACTION = "SUBTRACTION";
    /** Multiplication operation for Maths game */
    public static final String MATH_MULTIPLICATION = "MULTIPLICATION";
    /** Division operation for Maths game */
    public static final String MATH_DIVISION = "DIVISION";

    // ==================== SHARED PREFERENCES KEYS ====================
    /** Key for tracking if this is the first app launch */
    public static final String PREF_FIRST_LAUNCH = "first_launch";
    /** Key for storing the current logged-in user's ID */
    public static final String PREF_CURRENT_USER_ID = "current_user_id";
    /** Key for storing the current user type (ADMIN or CHILD) */
    public static final String PREF_CURRENT_USER_TYPE = "current_user_type"; // ADMIN or CHILD
} 