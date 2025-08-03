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
    /** Identifier for the 3D Shooter game */
    public static final String GAME_SHOOTER_3D = "SHOOTER_3D";
    /** Identifier for the Obstacle game */
    public static final String GAME_OBSTACLE = "OBSTACLE";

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