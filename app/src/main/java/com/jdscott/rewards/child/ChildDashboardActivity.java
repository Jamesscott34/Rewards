/**
 * Child Dashboard Activity for Children's Rewards App
 * 
 * This activity provides the main interface for child users after login.
 * It displays a welcome message, current points balance, and navigation
 * buttons to access games and the rewards system.
 * 
 * The activity serves as the central hub for children to access all
 * available games and manage their rewards. It automatically refreshes
 * the points display when returning from games.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.child;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.MainActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Child;
import com.jdscott.rewards.games.maths.MathsGameActivity;
import com.jdscott.rewards.games.spellings.SpellingsGameActivity;
import com.jdscott.rewards.games.maze.MazeGameActivity;
import com.jdscott.rewards.games.obstacle.ObstacleGameActivity;
import com.jdscott.rewards.games.shooter.ShooterGameActivity;
import com.jdscott.rewards.games.shooter3d.Shooter3DGameActivity;
import com.jdscott.rewards.games.hangman.HangmanGameActivity;
import com.jdscott.rewards.rewards.RewardsActivity;

/**
 * Activity for child dashboard and game navigation.
 * Provides interface for accessing games and rewards system.
 */
public class ChildDashboardActivity extends AppCompatActivity {
    
    /** Database instance for child data operations */
    private AppDatabase database;
    
    /** Shared preferences for session management */
    private SharedPreferences preferences;
    
    /** TextView for displaying welcome message */
    private TextView welcomeTextView;
    
    /** TextView for displaying current points */
    private TextView pointsTextView;

    /**
     * Called when the activity is first created.
     * Initializes the UI components and sets up event listeners.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_dashboard);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Initialize UI components
        welcomeTextView = findViewById(R.id.tv_welcome);
        pointsTextView = findViewById(R.id.tv_points);
        Button rewardsButton = findViewById(R.id.btn_rewards);
        Button mathsButton = findViewById(R.id.btn_maths);
        Button spellingsButton = findViewById(R.id.btn_spellings);
        Button mazeButton = findViewById(R.id.btn_maze);
        Button shooterButton = findViewById(R.id.btn_shooter);
        Button shooter3DButton = findViewById(R.id.btn_shooter3d);
        Button hangmanButton = findViewById(R.id.btn_hangman);
        Button obstacleButton = findViewById(R.id.btn_obstacle);
        Button choresButton = findViewById(R.id.btn_chores);
        Button logoutButton = findViewById(R.id.btn_logout);

        // Set up button click listeners
        rewardsButton.setOnClickListener(v -> openRewards());
        mathsButton.setOnClickListener(v -> openGame(Constants.GAME_MATHS));
        spellingsButton.setOnClickListener(v -> openGame(Constants.GAME_SPELLINGS));
        mazeButton.setOnClickListener(v -> openGame(Constants.GAME_MAZE));
        shooterButton.setOnClickListener(v -> openGame(Constants.GAME_SHOOTER));
        shooter3DButton.setOnClickListener(v -> openGame(Constants.GAME_SHOOTER_3D));
        hangmanButton.setOnClickListener(v -> openGame(Constants.GAME_HANGMAN));
        obstacleButton.setOnClickListener(v -> openGame(Constants.GAME_OBSTACLE));
        choresButton.setOnClickListener(v -> openChores());
        logoutButton.setOnClickListener(v -> logout());

        // Load child information and points
        loadChildInfo();
    }

    /**
     * Loads and displays the child's information and current points balance.
     * Performs database operations in background thread.
     */
    private void loadChildInfo() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            new Thread(() -> {
                // Query database for child info and points
                Child child = database.childDao().getChildById(childId);
                int totalPoints = database.pointsLedgerDao().getTotalPointsForChild(childId);
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    if (child != null) {
                        welcomeTextView.setText("Welcome, " + child.getName() + "! 👋");
                        pointsTextView.setText("Total Points: " + totalPoints + " 🎯");
                    }
                });
            }).start();
        }
    }

    /**
     * Opens the rewards activity for the child.
     */
    private void openRewards() {
        Intent intent = new Intent(this, RewardsActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the specified game activity based on game type.
     * 
     * @param gameType The type of game to open (from Constants)
     */
    private void openGame(String gameType) {
        Intent intent = null;
        
        // Create appropriate intent based on game type
        switch (gameType) {
            case Constants.GAME_MATHS:
                intent = new Intent(this, MathsGameActivity.class);
                break;
            case Constants.GAME_SPELLINGS:
                intent = new Intent(this, SpellingsGameActivity.class);
                break;
            case Constants.GAME_MAZE:
                intent = new Intent(this, MazeGameActivity.class);
                break;
            case Constants.GAME_OBSTACLE:
                intent = new Intent(this, ObstacleGameActivity.class);
                break;
            case Constants.GAME_SHOOTER:
                intent = new Intent(this, ShooterGameActivity.class);
                break;
            case Constants.GAME_SHOOTER_3D:
                intent = new Intent(this, Shooter3DGameActivity.class);
                break;
            case Constants.GAME_HANGMAN:
                // Show "Coming Soon" message for unimplemented games
                android.widget.Toast.makeText(this, "Coming Soon! 🎮", android.widget.Toast.LENGTH_SHORT).show();
                return;
        }
        
        // Start the game activity if intent was created
        if (intent != null) {
            startActivity(intent);
        }
    }

    /**
     * Opens the chores activity for the child.
     */
    private void openChores() {
        Intent intent = new Intent(this, com.jdscott.rewards.child.ChoresActivity.class);
        startActivity(intent);
    }

    /**
     * Logs out the current child user and returns to the main activity.
     * Clears session data and resets the activity stack.
     */
    private void logout() {
        // Clear session data
        preferences.edit()
                .remove(Constants.PREF_CURRENT_USER_ID)
                .remove(Constants.PREF_CURRENT_USER_TYPE)
                .apply();

        // Navigate to main activity and clear activity stack
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Handles the back button press to return to login screen.
     */
    @Override
    public void onBackPressed() {
        // Clear session data
        preferences.edit()
                .remove(Constants.PREF_CURRENT_USER_ID)
                .remove(Constants.PREF_CURRENT_USER_TYPE)
                .apply();

        // Navigate to main activity and clear activity stack
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Called when the activity becomes visible to the user.
     * Refreshes the child information and points display.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadChildInfo(); // Refresh points when returning from games
    }
} 