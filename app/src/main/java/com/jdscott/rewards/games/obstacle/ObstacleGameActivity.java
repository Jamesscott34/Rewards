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
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Enhanced Obstacle Game Activity for Children's Rewards App
 * 
 * This activity provides an improved endless runner-style obstacle game with:
 * - Enhanced player physics with gravity and jumping
 * - Better obstacle generation and collision detection
 * - Improved touch controls with screen area detection
 * - Speed control mechanics (speed up/slow down)
 * - More responsive game loop
 * - Better visual feedback
 * 
 * @author Development Team
 * @version 2.0.0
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
    
    // Enhanced Player properties
    private float playerX = 200;
    private float playerY = 700;
    private float playerVelocityY = 0;
    private float playerVelocityX = 0;
    private int playerWidth = 80;
    private int playerHeight = 80;
    private int playerSpeed = 10;
    private int jumpsLeft = 2;
    private boolean isDead = false;
    
    // Enhanced Game physics
    private static final float GRAVITY = 1.5f;
    private static final float JUMP_POWER = -30f;
    private static final float GROUND_Y = 700;
    private static final float MOVE_SPEED = 3f;
    
    // Enhanced Obstacles
    private List<Obstacle> obstacles;
    private long lastObstacleTime = 0;
    private static final long OBSTACLE_SPAWN_INTERVAL = 2000; // 2 seconds
    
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
     * Enhanced Obstacle class with better collision detection
     */
    public static class Obstacle {
        public float x, y, width, height;
        public boolean active;
        
        public Obstacle(int screenWidth, int screenHeight) {
            this.x = screenWidth + new Random().nextInt(200);
            this.y = 700;
            this.width = 100;
            this.height = 100;
            this.active = true;
        }
        
        public void update(int speed) {
            x -= speed;
        }
        
        public boolean isOffScreen() {
            return x + width < 0;
        }
        
        public boolean collidesWith(Player player) {
            return RectF.intersects(player.getRect(), new RectF(x, y, x + width, y + height));
        }
        
        public RectF getBounds() {
            return new RectF(x, y, x + width, y + height);
        }
    }
    
    /**
     * Enhanced Player class with better physics
     */
    public static class Player {
        private float x = 200, y = 700;
        private float vy = 0;
        private int width = 80, height = 80;
        private int speed = 10;
        private int jumpsLeft = 2;
        private boolean dead = false;
        
        public void update() {
            vy += GRAVITY;
            y += vy;
            
            if (y > GROUND_Y) {
                y = GROUND_Y;
                vy = 0;
                jumpsLeft = 2;
            }
        }
        
        public void jump() {
            if (jumpsLeft > 0) {
                vy = JUMP_POWER;
                jumpsLeft--;
            }
        }
        
        public void speedUp() {
            speed += 2;
            if (speed > 30) speed = 30;
        }
        
        public void slowDown() {
            speed -= 2;
            if (speed < 2) speed = 2;
        }
        
        public RectF getRect() {
            return new RectF(x, y, x + width, y + height);
        }
        
        public int getSpeed() {
            return speed;
        }
        
        public boolean isDead() {
            return dead;
        }
        
        public void setDead(boolean val) {
            dead = val;
        }
        
        public float getX() { return x; }
        public float getY() { return y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public int getJumpsLeft() { return jumpsLeft; }
    }
    
    // Player instance
    private Player player;
    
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
        player = new Player();
        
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
    }
    
    /**
     * Starts a new game
     */
    private void startNewGame() {
        gameActive = true;
        gamePaused = false;
        isDead = false;
        
        // Reset player
        player = new Player();
        
        // Clear obstacles
        obstacles.clear();
        lastObstacleTime = 0;
        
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
        player.update();
        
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
     * Updates all active obstacles
     */
    private void updateObstacles() {
        Iterator<Obstacle> iterator = obstacles.iterator();
        while (iterator.hasNext()) {
            Obstacle obstacle = iterator.next();
            obstacle.update(player.getSpeed());
            
            if (obstacle.isOffScreen()) {
                iterator.remove();
            }
        }
    }
    
    /**
     * Spawns new obstacles based on timer
     */
    private void spawnObstacles() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastObstacleTime > OBSTACLE_SPAWN_INTERVAL) {
            obstacles.add(new Obstacle((int)gameWidth, (int)gameHeight));
            lastObstacleTime = currentTime;
        }
    }
    
    /**
     * Checks for collisions between player and obstacles
     */
    private void checkCollisions() {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.active && obstacle.collidesWith(player)) {
                player.setDead(true);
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
        if (obstacles.size() > 0 && obstacles.get(obstacles.size() - 1).x < gameWidth * 0.5f) {
            // Check if we've survived long enough
            if (System.currentTimeMillis() - lastObstacleTime > OBSTACLE_SPAWN_INTERVAL * 3) {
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
        
        // Show level completion dialog
        new AlertDialog.Builder(this)
            .setTitle("Level Complete!")
            .setMessage("Great job! You completed level " + (currentLevel - 1) + "!")
            .setPositiveButton("Continue", (dialog, which) -> {
                // Reset for next level
                obstacles.clear();
                lastObstacleTime = 0;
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
            player.slowDown();
        }
    }
    
    /**
     * Handles right movement
     */
    public void moveRight() {
        if (gameActive && !gamePaused) {
            player.speedUp();
        }
    }
    
    /**
     * Handles jumping
     */
    public void jump() {
        if (gameActive && !gamePaused) {
            player.jump();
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
    public Player getPlayer() { return player; }
    public List<Obstacle> getObstacles() { return obstacles; }
    public float getGameWidth() { return gameWidth; }
    public float getGameHeight() { return gameHeight; }
    public float getGroundY() { return GROUND_Y; }
    public boolean isGameActive() { return gameActive; }
    public boolean isPlayerDead() { return player.isDead(); }
    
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
    }
} 