package com.jdscott.rewards.games.shooter3d;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.rewards.RewardsEngine;

/**
 * 3D Shooter Game Activity for Children's Rewards App
 * 
 * This activity provides a 3D maze shooter game using LibGDX.
 * Players navigate through a 3D maze with FPS-style controls,
 * shoot projectiles, and complete objectives.
 * 
 * Features include:
 * - 3D maze environment with walls and obstacles
 * - FPS-style camera controls (touch to look, virtual joystick to move)
 * - Shooting mechanics with raycasting
 * - Collision detection with walls
 * - Progressive difficulty and scoring system
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class Shooter3DGameActivity extends AndroidApplication {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    // LibGDX handles its own UI
    
    // Game State
    private int currentLevel = 1;
    private int completedLevels = 0;
    private int totalAttempts = 0;
    private int playerLives = 3;
    private boolean gameCompleted = false;
    private boolean gameFailed = false;
    private boolean isPaused = false;
    
    // LibGDX Game Instance
    private Shooter3DGame shooter3DGame;
    
    /**
     * Called when the activity is first created.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);

        // Configure Android application for LibGDX
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;
        config.useWakelock = true;
        
        // Initialize LibGDX game
        shooter3DGame = new Shooter3DGame(this);
        initialize(shooter3DGame, config);
    }
    
    /**
     * Initializes all UI components.
     */
    private void initializeViews() {
        // LibGDX handles its own UI
    }
    
    /**
     * Sets up click listeners for all buttons.
     */
    private void setupButtons() {
        // LibGDX handles its own UI
    }
    
    /**
     * Starts a new 3D shooter game.
     */
    private void startNewGame() {
        // Reset game state
        gameCompleted = false;
        gameFailed = false;
        playerLives = 3;
        isPaused = false;
        
        // Restart the LibGDX game
        if (shooter3DGame != null) {
            shooter3DGame.dispose();
        }
        
        shooter3DGame = new Shooter3DGame(this);
    }
    
    /**
     * Toggles the pause state of the game.
     */
    private void togglePause() {
        isPaused = !isPaused;
        if (shooter3DGame != null) {
            shooter3DGame.setPaused(isPaused);
        }
    }
    
    /**
     * Called when the player completes a level.
     */
    public void onLevelCompleted() {
        gameCompleted = true;
        completedLevels++;
        currentLevel++;
        totalAttempts++;
        
        // Award points
        awardPoints();
        
        Toast.makeText(this, "🎉 Level completed! +1 point", Toast.LENGTH_LONG).show();
        updateDisplay();
    }
    
    /**
     * Called when the player fails the level.
     */
    public void onLevelFailed() {
        gameFailed = true;
        totalAttempts++;
        
        Toast.makeText(this, "💀 Game Over! Try again", Toast.LENGTH_LONG).show();
        updateDisplay();
    }
    
    /**
     * Called when the player takes damage.
     */
    public void onPlayerDamaged() {
        playerLives--;
        
        Toast.makeText(this, "Player hit! Lives: " + playerLives, Toast.LENGTH_SHORT).show();
        
        if (playerLives <= 0) {
            onLevelFailed();
        } else {
            updateDisplay();
        }
    }
    
    /**
     * Awards points to the current user for completing the level.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_SHOOTER_3D, "Level " + currentLevel, 1, 1, 
                "3D Shooter game - Level " + currentLevel + " completed");
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_SHOOTER_3D, "Level " + currentLevel, 1, 1);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
        }
    }
    
    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        // LibGDX handles its own UI
    }
    
    // Getter methods for game state
    public int getCurrentLevel() { return currentLevel; }
    public int getPlayerLives() { return playerLives; }
    public boolean isGameCompleted() { return gameCompleted; }
    public boolean isGameFailed() { return gameFailed; }
    public boolean isPaused() { return isPaused; }
    
    /**
     * Called when the activity is being destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Clean up LibGDX resources
        if (shooter3DGame != null) {
            shooter3DGame.dispose();
        }
        
        rewardsEngine.shutdown();
    }
    
    /**
     * Called when the activity is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (shooter3DGame != null) {
            shooter3DGame.pause();
        }
    }
    
    /**
     * Called when the activity is resumed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (shooter3DGame != null) {
            shooter3DGame.resume();
        }
    }
} 