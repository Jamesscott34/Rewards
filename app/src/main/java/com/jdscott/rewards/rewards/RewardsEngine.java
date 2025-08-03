/**
 * Rewards Engine for Children's Rewards App
 * 
 * This class implements the core rewards logic for the application.
 * It handles points calculation, award distribution, redemption processing,
 * and weekly limit management for cash redemptions.
 * 
 * The engine uses background threading for database operations to ensure
 * smooth UI performance and provides methods for all reward-related operations.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.rewards;

import android.content.Context;

import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.PointsLedger;
import com.jdscott.rewards.data.entity.WeeklyLimit;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Core rewards engine that manages points, redemptions, and weekly limits.
 * Provides thread-safe operations for all reward-related functionality.
 */
public class RewardsEngine {
    
    /** Database instance for data persistence */
    private final AppDatabase database;
    
    /** Executor service for background database operations */
    private final ExecutorService executor;

    /**
     * Constructor for RewardsEngine.
     * Initializes database connection and background executor.
     * 
     * @param context The application context
     */
    public RewardsEngine(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executor = Executors.newSingleThreadExecutor();
    }

    // ==================== POINTS AWARDING ====================
    
    /**
     * Awards points to a child based on game performance.
     * Calculates points according to game-specific rules and records the transaction.
     * 
     * @param childId The ID of the child to award points to
     * @param gameType The type of game played
     * @param difficulty The difficulty level of the game
     * @param correct The number of correct answers/actions
     * @param total The total number of questions/actions
     * @param notes Descriptive notes about the game session
     */
    public void awardPoints(int childId, String gameType, String difficulty, int correct, int total, String notes) {
        executor.execute(() -> {
            int pointsEarned = calculatePoints(gameType, correct, total);
            if (pointsEarned > 0) {
                PointsLedger ledger = new PointsLedger(childId, Constants.LEDGER_TYPE_EARN, pointsEarned, notes);
                database.pointsLedgerDao().insert(ledger);
            }
        });
    }

    /**
     * Calculates points earned based on game type and performance.
     * Uses game-specific scoring rules defined in Constants.
     * 
     * @param gameType The type of game played
     * @param correct The number of correct answers/actions
     * @param total The total number of questions/actions
     * @return The number of points earned
     */
    private int calculatePoints(String gameType, int correct, int total) {
        switch (gameType) {
            case Constants.GAME_MATHS:
                return (correct / 10) * Constants.MATHS_POINTS_PER_10_CORRECT;
            case Constants.GAME_SPELLINGS:
                return (correct / 10) * Constants.SPELLINGS_POINTS_PER_10_CORRECT;
            case Constants.GAME_MAZE:
                return correct * Constants.MAZE_POINTS_PER_LEVEL; // correct = levels completed
            case Constants.GAME_SHOOTER:
                return correct * Constants.SHOOTER_POINTS_PER_LEVEL; // correct = levels completed
            case Constants.GAME_HANGMAN:
                return (correct / 5) * Constants.HANGMAN_POINTS_PER_5_WORDS;
            case Constants.GAME_OBSTACLE:
                return correct * Constants.OBSTACLE_POINTS_PER_LEVEL; // correct = levels completed
            default:
                return 0;
        }
    }

    // ==================== POINTS QUERYING ====================
    
    /**
     * Gets the total points balance for a child.
     * 
     * @param childId The ID of the child
     * @return The total points balance
     */
    public int getTotalPoints(int childId) {
        return database.pointsLedgerDao().getTotalPointsForChild(childId);
    }

    /**
     * Converts points to Euro balance.
     * 
     * @param childId The ID of the child
     * @return The Euro balance equivalent to the child's points
     */
    public double getEuroBalance(int childId) {
        int points = getTotalPoints(childId);
        return (double) points / Constants.POINTS_PER_EURO;
    }

    // ==================== WEEKLY CASH LIMITS ====================
    
    /**
     * Calculates the available weekly cash redemption amount.
     * 
     * @param childId The ID of the child
     * @return The available weekly cash amount in Euros
     */
    public double getWeeklyCashAvailable(int childId) {
        int weeklyRedeemed = getWeeklyCashRedeemed(childId);
        return Math.max(0, Constants.MAX_WEEKLY_CASH_EURO - (weeklyRedeemed / 100.0));
    }

    /**
     * Gets the amount of cash already redeemed this week.
     * 
     * @param childId The ID of the child
     * @return The amount redeemed in cents
     */
    private int getWeeklyCashRedeemed(int childId) {
        long weekStart = getWeekStartEpoch();
        WeeklyLimit limit = database.weeklyLimitDao().getWeeklyLimit(childId, weekStart);
        return limit != null ? limit.getTotalRedeemedCents() : 0;
    }

    /**
     * Calculates the start of the current week in milliseconds since epoch.
     * 
     * @return The week start timestamp
     */
    private long getWeekStartEpoch() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    // ==================== REDEMPTION METHODS ====================
    
    /**
     * Checks if a child can redeem the specified amount of cash.
     * 
     * @param childId The ID of the child
     * @param euroAmount The amount to redeem in Euros
     * @return true if the redemption is allowed, false otherwise
     */
    public boolean canRedeemCash(int childId, double euroAmount) {
        double weeklyAvailable = getWeeklyCashAvailable(childId);
        return euroAmount <= weeklyAvailable;
    }

    /**
     * Processes a cash redemption for a child.
     * Deducts points and updates weekly limit tracking.
     * 
     * @param childId The ID of the child
     * @param euroAmount The amount to redeem in Euros
     * @param notes Descriptive notes about the redemption
     * @throws IllegalArgumentException if the redemption exceeds weekly limit
     */
    public void redeemCash(int childId, double euroAmount, String notes) {
        if (!canRedeemCash(childId, euroAmount)) {
            throw new IllegalArgumentException("Cannot redeem more than weekly limit");
        }

        executor.execute(() -> {
            int pointsToDeduct = (int) (euroAmount * Constants.POINTS_PER_EURO);
            int centsToAdd = (int) (euroAmount * 100);

            // Add to points ledger
            PointsLedger ledger = new PointsLedger(childId, Constants.LEDGER_TYPE_CASH_REDEEM, -pointsToDeduct, notes);
            database.pointsLedgerDao().insert(ledger);

            // Update weekly limit
            long weekStart = getWeekStartEpoch();
            WeeklyLimit limit = database.weeklyLimitDao().getWeeklyLimit(childId, weekStart);
            if (limit == null) {
                limit = new WeeklyLimit(childId, weekStart, centsToAdd);
                database.weeklyLimitDao().insert(limit);
            } else {
                limit.setTotalRedeemedCents(limit.getTotalRedeemedCents() + centsToAdd);
                database.weeklyLimitDao().update(limit);
            }
        });
    }

    /**
     * Processes a toy redemption for a child.
     * Deducts points equivalent to the toy's value.
     * 
     * @param childId The ID of the child
     * @param toyName The name of the toy being redeemed
     * @param toyValue The value of the toy in Euros
     * @param notes Descriptive notes about the redemption
     */
    public void redeemToy(int childId, String toyName, double toyValue, String notes) {
        executor.execute(() -> {
            int pointsToDeduct = (int) (toyValue * Constants.POINTS_PER_EURO);
            PointsLedger ledger = new PointsLedger(childId, Constants.LEDGER_TYPE_TOY_REDEEM, -pointsToDeduct, notes);
            database.pointsLedgerDao().insert(ledger);
        });
    }

    // ==================== CLEANUP ====================
    
    /**
     * Shuts down the background executor service.
     * Should be called when the engine is no longer needed.
     */
    public void shutdown() {
        executor.shutdown();
    }
} 