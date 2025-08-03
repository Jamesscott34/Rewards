package com.jdscott.rewards.games.obstacle;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.rewards.RewardsEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.rewards.RewardsEngine;

/**
 * Obstacle Game Activity for Children's Rewards App
 * 
 * This activity provides an endless runner-style obstacle game where players
 * control a square character that must jump over randomly generated obstacles.
 * Players start on the left side and move right, jumping over obstacles to survive.
 * 
 * Features include:
 * - Player character (square) with left/right movement and jumping
 * - Randomly generated obstacles that the player must jump over
 * - Collision detection with obstacles
 * - Game reset when player hits an obstacle
 * - Progressive difficulty with increasing obstacle frequency
 * - Point system (1 point per level completed)
 * - Touch controls and button controls
 * - Visual feedback and animations
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class ObstacleGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for obstacle generation */
    private Random random;
    
    // UI Components
    private ObstacleView obstacleView;
    private TextView levelTextView;
    private TextView scoreTextView;
    private TextView statsTextView;
    private Button leftButton;
    private Button rightButton;
    private Button jumpButton;
    private Button newGameButton;
    
    // Game State
    private int currentLevel = 1;
    private int completedLevels = 0;
    private int totalAttempts = 0;
    private boolean gameActive = false;
    private boolean gamePaused = false;
    
    // Player properties
    private float playerX = 100;
    private float playerY = 300;
    private float playerWidth = 40;
    private float playerHeight = 40;
    private float playerVelocityY = 0;
    private float playerVelocityX = 0;
    private boolean isJumping = false;
    private boolean isGrounded = true;
    
    // Game physics
    private static final float GRAVITY = 0.8f;
    private static final float JUMP_FORCE = -15f;
    private static final float GROUND_Y = 300;
    private static final float MOVE_SPEED = 3f;
    
    // Obstacles
    private List<Obstacle> obstacles;
    private float obstacleSpeed = 2f;
    private int obstacleSpawnTimer = 0;
    private int obstacleSpawnInterval = 120; // frames between obstacle spawns
    
    // Game area
    private float gameWidth = 800;
    private float gameHeight = 400;
    private float screenWidth;
    private float screenHeight;
    
    // Game loop
    private Handler gameHandler;
    private Runnable gameRunnable;
    private static final int GAME_TICK_RATE = 16; // ~60 FPS
    
    /**
     * Obstacle class to represent barriers in the game
     */
    public static class Obstacle {
        public float x, y, width, height;
        public boolean active;
        
        public Obstacle(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.active = true;
        }
        
        public void update(float speed) {
            x -= speed;
        }
        
        public boolean isOffScreen() {
            return x + width < 0;
        }
        
        public RectF getBounds() {
            return new RectF(x, y, x + width, y + height);
        }
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_obstacle_game);
        
        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();
        obstacles = new ArrayList<>();
        
        // Initialize UI
        initializeViews();
        setupButtons();
        
        // Start game loop
        gameHandler = new Handler();
        gameRunnable = new Runnable() {
            @Override
            public void run() {
                if (gameActive && !gamePaused) {
                    updateGame();
                    obstacleView.invalidate();
                }
                gameHandler.postDelayed(this, GAME_TICK_RATE);
            }
        };
        
        // Start the game
        startNewGame();
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeViews() {
        obstacleView = findViewById(R.id.obstacle_view);
        levelTextView = findViewById(R.id.tv_level);
        scoreTextView = findViewById(R.id.tv_score);
        statsTextView = findViewById(R.id.tv_stats);
        leftButton = findViewById(R.id.btn_left);
        rightButton = findViewById(R.id.btn_right);
        jumpButton = findViewById(R.id.btn_jump);
        newGameButton = findViewById(R.id.btn_new_game);
        
        // Set up the game view
        obstacleView.setGameActivity(this);
        
        // Get screen dimensions
        screenWidth = getResources().getDisplayMetrics().widthPixels;
        screenHeight = getResources().getDisplayMetrics().heightPixels;
        gameWidth = screenWidth - 100; // Leave some margin
        gameHeight = screenHeight * 0.6f; // Use 60% of screen height
    }
    
    /**
     * Sets up button click listeners
     */
    private void setupButtons() {
        leftButton.setOnClickListener(v -> moveLeft());
        rightButton.setOnClickListener(v -> moveRight());
        jumpButton.setOnClickListener(v -> jump());
        newGameButton.setOnClickListener(v -> startNewGame());
        
        // Set up continuous movement for buttons
        setupContinuousMovement(leftButton, -1);
        setupContinuousMovement(rightButton, 1);
    }
    
    /**
     * Sets up continuous movement for directional buttons
     */
    private void setupContinuousMovement(Button button, int direction) {
        button.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startContinuousMovement(direction);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    stopContinuousMovement();
                    break;
            }
            return false;
        });
    }
    
    private boolean isMoving = false;
    private int currentMoveDirection = 0;
    private Handler movementHandler;
    private Runnable movementRunnable;
    
    /**
     * Starts continuous movement in the specified direction
     */
    private void startContinuousMovement(int direction) {
        if (isMoving && currentMoveDirection == direction) return;
        
        isMoving = true;
        currentMoveDirection = direction;
        
        if (movementHandler == null) {
            movementHandler = new Handler();
        }
        
        movementRunnable = new Runnable() {
            @Override
            public void run() {
                if (isMoving && gameActive && !gamePaused) {
                    playerVelocityX = direction * MOVE_SPEED;
                    movementHandler.postDelayed(this, 16); // ~60 FPS
                }
            }
        };
        
        movementHandler.post(movementRunnable);
    }
    
    /**
     * Stops continuous movement
     */
    private void stopContinuousMovement() {
        isMoving = false;
        currentMoveDirection = 0;
        playerVelocityX = 0;
        
        if (movementHandler != null && movementRunnable != null) {
            movementHandler.removeCallbacks(movementRunnable);
        }
    }
    
    /**
     * Starts a new game
     */
    private void startNewGame() {
        gameActive = true;
        gamePaused = false;
        
        // Reset player position
        playerX = 100;
        playerY = GROUND_Y;
        playerVelocityY = 0;
        playerVelocityX = 0;
        isJumping = false;
        isGrounded = true;
        
        // Clear obstacles
        obstacles.clear();
        obstacleSpawnTimer = 0;
        
        // Reset level if game over
        if (!gameActive) {
            currentLevel = 1;
            completedLevels = 0;
        }
        
        // Start game loop
        gameHandler.post(gameRunnable);
        
        updateDisplay();
    }
    
    /**
     * Updates the game state each frame
     */
    private void updateGame() {
        // Update player physics
        updatePlayer();
        
        // Update obstacles
        updateObstacles();
        
        // Spawn new obstacles
        spawnObstacles();
        
        // Check collisions
        checkCollisions();
        
        // Check level completion
        checkLevelCompletion();
    }
    
    /**
     * Updates player physics and movement
     */
    private void updatePlayer() {
        // Apply gravity
        if (!isGrounded) {
            playerVelocityY += GRAVITY;
        }
        
        // Update position
        playerY += playerVelocityY;
        playerX += playerVelocityX;
        
        // Ground collision
        if (playerY >= GROUND_Y) {
            playerY = GROUND_Y;
            playerVelocityY = 0;
            isGrounded = true;
            isJumping = false;
        }
        
        // Screen boundaries
        if (playerX < 0) playerX = 0;
        if (playerX > gameWidth - playerWidth) playerX = gameWidth - playerWidth;
    }
    
    /**
     * Updates all active obstacles
     */
    private void updateObstacles() {
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle obstacle = obstacles.get(i);
            obstacle.update(obstacleSpeed);
            
            // Remove obstacles that are off screen
            if (obstacle.isOffScreen()) {
                obstacles.remove(i);
            }
        }
    }
    
    /**
     * Spawns new obstacles based on timer and level
     */
    private void spawnObstacles() {
        obstacleSpawnTimer++;
        
        if (obstacleSpawnTimer >= obstacleSpawnInterval) {
            spawnObstacle();
            obstacleSpawnTimer = 0;
            
            // Increase difficulty
            obstacleSpawnInterval = Math.max(60, obstacleSpawnInterval - 2);
        }
    }
    
    /**
     * Spawns a new obstacle
     */
    private void spawnObstacle() {
        float obstacleWidth = 30 + random.nextFloat() * 20;
        float obstacleHeight = 40 + random.nextFloat() * 30;
        float obstacleX = gameWidth;
        float obstacleY = GROUND_Y - obstacleHeight;
        
        Obstacle obstacle = new Obstacle(obstacleX, obstacleY, obstacleWidth, obstacleHeight);
        obstacles.add(obstacle);
    }
    
    /**
     * Checks for collisions between player and obstacles
     */
    private void checkCollisions() {
        RectF playerBounds = new RectF(playerX, playerY, playerX + playerWidth, playerY + playerHeight);
        
        for (Obstacle obstacle : obstacles) {
            if (obstacle.active && RectF.intersects(playerBounds, obstacle.getBounds())) {
                gameOver();
                return;
            }
        }
    }
    
    /**
     * Checks if the current level is completed
     */
    private void checkLevelCompletion() {
        // Level is completed after surviving for a certain time
        // For now, we'll use a simple time-based completion
        if (obstacles.size() > 0 && obstacles.get(obstacles.size() - 1).x < gameWidth * 0.5f) {
            // Check if we've survived long enough
            if (obstacleSpawnTimer > obstacleSpawnInterval * 3) {
                completeLevel();
            }
        }
    }
    
    /**
     * Handles game over
     */
    private void gameOver() {
        gameActive = false;
        totalAttempts++;
        
        new AlertDialog.Builder(this)
            .setTitle("Game Over!")
            .setMessage("You hit an obstacle! Try again?")
            .setPositiveButton("New Game", (dialog, which) -> startNewGame())
            .setNegativeButton("Back to Menu", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
    
    /**
     * Completes the current level
     */
    private void completeLevel() {
        completedLevels++;
        currentLevel++;
        
        // Award points
        awardPoints();
        
        // Increase difficulty
        obstacleSpeed += 0.5f;
        
        // Show level completion dialog
        new AlertDialog.Builder(this)
            .setTitle("Level Complete!")
            .setMessage("Great job! You completed level " + (currentLevel - 1) + "!")
            .setPositiveButton("Continue", (dialog, which) -> {
                // Reset for next level
                obstacles.clear();
                obstacleSpawnTimer = 0;
                updateDisplay();
            })
            .setCancelable(false)
            .show();
    }
    
    /**
     * Awards points for completing a level
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_OBSTACLE, "Level " + (currentLevel - 1), 
                1, 1, "Obstacle Game Level " + (currentLevel - 1));
        }
    }
    
    /**
     * Handles left movement
     */
    public void moveLeft() {
        if (gameActive && !gamePaused) {
            playerVelocityX = -MOVE_SPEED;
        }
    }
    
    /**
     * Handles right movement
     */
    public void moveRight() {
        if (gameActive && !gamePaused) {
            playerVelocityX = MOVE_SPEED;
        }
    }
    
    /**
     * Handles jumping
     */
    public void jump() {
        if (gameActive && !gamePaused && isGrounded) {
            playerVelocityY = JUMP_FORCE;
            isGrounded = false;
            isJumping = true;
        }
    }
    
    /**
     * Updates the display with current game information
     */
    private void updateDisplay() {
        levelTextView.setText("Level: " + currentLevel);
        scoreTextView.setText("Completed: " + completedLevels);
        
        float successRate = totalAttempts > 0 ? 
            (float) completedLevels / totalAttempts * 100 : 0;
        statsTextView.setText(String.format("Attempts: %d | Success Rate: %.1f%%", 
            totalAttempts, successRate));
    }
    
    // Getter methods for the view
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public float getPlayerWidth() { return playerWidth; }
    public float getPlayerHeight() { return playerHeight; }
    public List<Obstacle> getObstacles() { return obstacles; }
    public float getGameWidth() { return gameWidth; }
    public float getGameHeight() { return gameHeight; }
    public float getGroundY() { return GROUND_Y; }
    public boolean isGameActive() { return gameActive; }
    
    @Override
    protected void onPause() {
        super.onPause();
        gamePaused = true;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        gamePaused = false;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameHandler != null && gameRunnable != null) {
            gameHandler.removeCallbacks(gameRunnable);
        }
        if (movementHandler != null && movementRunnable != null) {
            movementHandler.removeCallbacks(movementRunnable);
        }
    }
} 