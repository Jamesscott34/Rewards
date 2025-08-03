package com.jdscott.rewards.games.shooter;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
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

/**
 * Shooter Game Activity for Children's Rewards App
 * 
 * This activity provides a shooter game where players navigate through mazes
 * while avoiding and shooting enemies. Players must eliminate all enemies to
 * progress to the next level.
 * 
 * Features include:
 * - Player movement and shooting
 * - Enemy AI with pathfinding and shooting
 * - Life system (3 hits = restart)
 * - Progressive difficulty (more enemies, tougher enemies)
 * - Wall collision detection
 * - Point system (1 point per completed level)
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class ShooterGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for game elements */
    private Random random;
    
    // UI Components
    private ShooterView shooterView;
    private TextView levelTextView;
    private TextView scoreTextView;
    private TextView statsTextView;
    private TextView lifeTextView;
    private Button playerSelectButton;
    private Button newGameButton;
    private Button upButton;
    private Button downButton;
    private Button leftButton;
    private Button rightButton;
    private Button shootButton;
    
    // Continuous movement variables
    private boolean isMoving = false;
    private int currentMoveDirectionX = 0;
    private int currentMoveDirectionY = 0;
    private Handler movementHandler;
    private Runnable movementRunnable;
    
    // Game State
    private int currentLevel = 1;
    private int completedLevels = 0;
    private int totalAttempts = 0;
    private int playerLives = 3;
    private boolean gameCompleted = false;
    private boolean gameFailed = false;
    
    // Player position and state
    private float playerX = 50;
    private float playerY = 50;
    private int playerDirection = 0; // 0=up, 1=right, 2=down, 3=left
    private float exitX = 750;
    private float exitY = 550;
    
    // Enemies system
    private List<Enemy> enemies;
    private int enemiesKilled = 0;
    private int totalEnemies = 3; // Start with 3 enemies
    
    // Projectiles system
    private List<Projectile> playerProjectiles;
    private List<Projectile> enemyProjectiles;
    
    // Map visibility system
    private boolean mapFullyVisible = true;
    private boolean mapHidden = false;
    private float visibilityRadius = 200;
    
    // Maze walls and grid
    private float[][] walls = new float[0][0];
    private int cellSize = 30;
    private char[][] mazeGrid;
    
    /**
     * Represents an enemy in the game.
     */
    public static class Enemy {
        public float x, y;
        public boolean alive;
        public int health;
        public int id;
        public float lastShotTime;
        public float moveTimer;
        
        public Enemy(float x, float y, int id) {
            this.x = x;
            this.y = y;
            this.alive = true;
            this.health = 1; // Start with 1 health
            this.id = id;
            this.lastShotTime = 0;
            this.moveTimer = 0;
        }
    }
    
    /**
     * Represents a projectile (bullet).
     */
    public static class Projectile {
        public float x, y;
        public float dx, dy;
        public boolean active;
        public boolean isPlayerProjectile;
        public float speed = 10;
        
        public Projectile(float x, float y, float dx, float dy, boolean isPlayerProjectile) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.active = true;
            this.isPlayerProjectile = isPlayerProjectile;
        }
        
        public void update() {
            x += dx * speed;
            y += dy * speed;
        }
    }
    
    /**
     * Called when the activity is first created.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shooter_game);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();
        enemies = new ArrayList<>();
        playerProjectiles = new ArrayList<>();
        enemyProjectiles = new ArrayList<>();
        
        // Initialize movement system
        movementHandler = new Handler();
        movementRunnable = new Runnable() {
            @Override
            public void run() {
                if (isMoving && !gameCompleted && !gameFailed) {
                    movePlayer(currentMoveDirectionX, currentMoveDirectionY);
                    movementHandler.postDelayed(this, 100);
                }
            }
        };

        initializeViews();
        setupButtons();
        generateNewLevel();
        updateDisplay();
        
        // Start enemy AI updates
        startEnemyAI();
    }
    
    /**
     * Initializes all UI components.
     */
    private void initializeViews() {
        shooterView = findViewById(R.id.shooter_view);
        levelTextView = findViewById(R.id.tv_level);
        scoreTextView = findViewById(R.id.tv_score);
        statsTextView = findViewById(R.id.tv_stats);
        lifeTextView = findViewById(R.id.tv_life);
        playerSelectButton = findViewById(R.id.btn_player_select);
        newGameButton = findViewById(R.id.btn_new_game);
        upButton = findViewById(R.id.btn_up);
        downButton = findViewById(R.id.btn_down);
        leftButton = findViewById(R.id.btn_left);
        rightButton = findViewById(R.id.btn_right);
        shootButton = findViewById(R.id.btn_shoot);
        
        // Set up shooter view
        shooterView.setGameActivity(this);
    }
    
    /**
     * Sets up click listeners for all buttons.
     */
    private void setupButtons() {
        playerSelectButton.setOnClickListener(v -> showPlayerSelectionDialog());
        newGameButton.setOnClickListener(v -> generateNewLevel());
        
        // Set up directional button listeners with continuous movement
        setupDirectionalButton(upButton, 0, -1);
        setupDirectionalButton(downButton, 0, 1);
        setupDirectionalButton(leftButton, -1, 0);
        setupDirectionalButton(rightButton, 1, 0);
        
        // Set up shoot button
        shootButton.setOnClickListener(v -> shoot());
    }
    
    /**
     * Sets up a directional button with continuous movement on long press.
     */
    private void setupDirectionalButton(Button button, int dx, int dy) {
        // Single tap movement
        button.setOnClickListener(v -> {
            if (!isMoving) {
                movePlayer(dx, dy);
            }
        });
        
        // Long press for continuous movement
        button.setOnLongClickListener(v -> {
            startContinuousMovement(dx, dy);
            return true;
        });
        
        // Stop movement when button is released
        button.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                stopContinuousMovement();
            }
            return false;
        });
    }
    
    /**
     * Starts continuous movement in the specified direction.
     */
    private void startContinuousMovement(int dx, int dy) {
        if (gameCompleted || gameFailed) return;
        
        isMoving = true;
        currentMoveDirectionX = dx;
        currentMoveDirectionY = dy;
        
        // Update player direction
        if (dx > 0) playerDirection = 1; // Right
        else if (dx < 0) playerDirection = 3; // Left
        else if (dy > 0) playerDirection = 2; // Down
        else if (dy < 0) playerDirection = 0; // Up
        
        movementHandler.post(movementRunnable);
    }
    
    /**
     * Stops continuous movement.
     */
    private void stopContinuousMovement() {
        isMoving = false;
        movementHandler.removeCallbacks(movementRunnable);
    }
    
    /**
     * Handles player shooting.
     */
    private void shoot() {
        if (gameCompleted || gameFailed) return;
        
        // Calculate shooting direction based on player direction
        float dx = 0, dy = 0;
        switch (playerDirection) {
            case 0: dy = -1; break; // Up
            case 1: dx = 1; break;  // Right
            case 2: dy = 1; break;  // Down
            case 3: dx = -1; break; // Left
        }
        
        // Create player projectile
        Projectile projectile = new Projectile(playerX, playerY, dx, dy, true);
        playerProjectiles.add(projectile);
        
        // Update display
        shooterView.invalidate();
    }
    
    /**
     * Shows a dialog for selecting player character.
     */
    private void showPlayerSelectionDialog() {
        String[] players = {"Square", "Circle", "Triangle"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Your Player")
                .setItems(players, (dialog, which) -> {
                    // For shooter game, player is always square
                    Toast.makeText(this, "Player is always Square in Shooter Game", Toast.LENGTH_SHORT).show();
                    shooterView.invalidate();
                })
                .show();
    }
    
    /**
     * Generates a new level with enemies.
     */
    private void generateNewLevel() {
        // Reset game state
        gameCompleted = false;
        gameFailed = false;
        enemiesKilled = 0;
        playerLives = 3;
        
        // Update enemy count based on level
        updateEnemyCount();
        
        // Update map visibility based on level
        updateMapVisibility();
        
        // Generate the maze first
        generateWalls();
        
        // Place player and exit
        placePlayerAndExit();
        
        // Generate enemies
        generateEnemies();
        
        // Clear projectiles
        playerProjectiles.clear();
        enemyProjectiles.clear();
        
        // Update display
        updateDisplay();
        shooterView.invalidate();
        
        Toast.makeText(this, "New level! Eliminate " + totalEnemies + " enemies", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Updates the number of enemies based on the current level.
     */
    private void updateEnemyCount() {
        totalEnemies = 3 + (currentLevel - 1) / 5; // Add 1 enemy every 5 levels
    }
    
    /**
     * Updates map visibility based on the current level.
     */
    private void updateMapVisibility() {
        if (currentLevel % 10 == 0) {
            mapHidden = true;
            mapFullyVisible = false;
        } else if (currentLevel % 5 == 0) {
            mapHidden = false;
            mapFullyVisible = false;
        } else {
            mapHidden = false;
            mapFullyVisible = true;
        }
    }
    
    /**
     * Places player and exit in valid maze positions.
     */
    private void placePlayerAndExit() {
        int mazeWidth = mazeGrid[0].length;
        int mazeHeight = mazeGrid.length;
        
        // Find valid starting position for player (top-left area)
        boolean playerPlaced = false;
        for (int y = 1; y < mazeHeight / 3; y++) {
            for (int x = 1; x < mazeWidth / 3; x++) {
                if (mazeGrid[y][x] == ' ') {
                    playerX = x * cellSize + cellSize / 2;
                    playerY = y * cellSize + cellSize / 2;
                    playerPlaced = true;
                    break;
                }
            }
            if (playerPlaced) break;
        }
        
        // Find valid position for exit (bottom-right area)
        boolean exitPlaced = false;
        for (int y = 2 * mazeHeight / 3; y < mazeHeight - 1; y++) {
            for (int x = 2 * mazeWidth / 3; x < mazeWidth - 1; x++) {
                if (mazeGrid[y][x] == ' ') {
                    exitX = x * cellSize + cellSize / 2;
                    exitY = y * cellSize + cellSize / 2;
                    exitPlaced = true;
                    break;
                }
            }
            if (exitPlaced) break;
        }
    }
    
    /**
     * Generates enemies at random positions in the maze.
     */
    private void generateEnemies() {
        enemies.clear();
        
        int mazeWidth = mazeGrid[0].length;
        int mazeHeight = mazeGrid.length;
        
        for (int i = 0; i < totalEnemies; i++) {
            // Generate random position for enemy
            int row, col;
            boolean validPosition = false;
            
            do {
                row = random.nextInt(mazeHeight - 2) + 1;
                col = random.nextInt(mazeWidth - 2) + 1;
                
                // Check if position is on a wall
                if (mazeGrid[row][col] != ' ') {
                    continue;
                }
                
                // Check if position is not too close to player start
                float enemyX = col * cellSize + cellSize / 2;
                float enemyY = row * cellSize + cellSize / 2;
                float distanceFromStart = (float) Math.sqrt(
                    Math.pow(enemyX - playerX, 2) + Math.pow(enemyY - playerY, 2)
                );
                
                validPosition = distanceFromStart > 150; // At least 150 pixels from start
                
                // Also check distance from other enemies
                for (Enemy existing : enemies) {
                    float distanceFromExisting = (float) Math.sqrt(
                        Math.pow(enemyX - existing.x, 2) + Math.pow(enemyY - existing.y, 2)
                    );
                    if (distanceFromExisting < 100) {
                        validPosition = false;
                        break;
                    }
                }
                
            } while (!validPosition);
            
            float enemyX = col * cellSize + cellSize / 2;
            float enemyY = row * cellSize + cellSize / 2;
            
            Enemy enemy = new Enemy(enemyX, enemyY, i + 1);
            
            // Make some enemies tougher after level 5
            if (currentLevel >= 5 && random.nextBoolean()) {
                enemy.health = 2;
            }
            
            enemies.add(enemy);
        }
    }
    
    /**
     * Generates a proper maze structure.
     */
    private void generateWalls() {
        int mazeWidth = 21;
        int mazeHeight = 21;
        
        int screenWidth = getResources().getDisplayMetrics().widthPixels - 100;
        int screenHeight = getResources().getDisplayMetrics().heightPixels - 300;
        int cellSize = Math.min(screenWidth / mazeWidth, screenHeight / mazeHeight);
        
        mazeGrid = generateMazeGrid(mazeWidth, mazeHeight);
        
        List<float[]> wallList = new ArrayList<>();
        
        for (int y = 0; y < mazeHeight; y++) {
            for (int x = 0; x < mazeWidth; x++) {
                if (mazeGrid[y][x] == '#') {
                    float x1 = x * cellSize;
                    float y1 = y * cellSize;
                    float x2 = (x + 1) * cellSize;
                    float y2 = (y + 1) * cellSize;
                    
                    wallList.add(new float[]{x1, y1, x2, y1});
                    wallList.add(new float[]{x1, y1, x1, y2});
                    wallList.add(new float[]{x2, y1, x2, y2});
                    wallList.add(new float[]{x1, y2, x2, y2});
                }
            }
        }
        
        walls = wallList.toArray(new float[0][4]);
        this.cellSize = cellSize;
    }
    
    /**
     * Generates a maze grid using recursive depth-first search.
     */
    private char[][] generateMazeGrid(int width, int height) {
        width = width % 2 == 0 ? width + 1 : width;
        height = height % 2 == 0 ? height + 1 : height;
        
        char[][] maze = new char[height][width];
        boolean[][] visited = new boolean[height][width];
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                maze[y][x] = '#';
            }
        }
        
        generateMazeRecursive(maze, visited, 1, 1);
        
        return maze;
    }
    
    /**
     * Recursive maze generation using depth-first search.
     */
    private void generateMazeRecursive(char[][] maze, boolean[][] visited, int x, int y) {
        visited[y][x] = true;
        maze[y][x] = ' ';
        
        int[][] directions = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        
        for (int i = directions.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] temp = directions[i];
            directions[i] = directions[j];
            directions[j] = temp;
        }
        
        for (int[] dir : directions) {
            int nx = x + dir[1];
            int ny = y + dir[0];
            
            if (isInBounds(nx, ny, maze[0].length, maze.length) && !visited[ny][nx]) {
                maze[y + dir[0] / 2][x + dir[1] / 2] = ' ';
                generateMazeRecursive(maze, visited, nx, ny);
            }
        }
    }
    
    /**
     * Checks if coordinates are within maze bounds.
     */
    private boolean isInBounds(int x, int y, int width, int height) {
        return x > 0 && x < width - 1 && y > 0 && y < height - 1;
    }
    
    /**
     * Handles player movement based on touch input.
     */
    public void handlePlayerMove(float x, float y) {
        if (gameCompleted || gameFailed) return;
        
        // Simple movement - move towards touch point
        float dx = x - playerX;
        float dy = y - playerY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            float moveSpeed = 20;
            float moveX = (dx / distance) * moveSpeed;
            float moveY = (dy / distance) * moveSpeed;
            
            // Update player direction based on movement
            if (Math.abs(dx) > Math.abs(dy)) {
                playerDirection = dx > 0 ? 1 : 3; // Right or Left
            } else {
                playerDirection = dy > 0 ? 2 : 0; // Down or Up
            }
            
            // Check wall collisions
            if (!checkWallCollision(playerX + moveX, playerY + moveY)) {
                playerX += moveX;
                playerY += moveY;
                
                // Check for exit collision
                checkExitCollision();
                
                updateDisplay();
                shooterView.invalidate();
            }
        }
    }
    
    /**
     * Handles player movement.
     */
    private void movePlayer(int dx, int dy) {
        if (gameCompleted || gameFailed) return;
        
        float moveSpeed = cellSize / 2;
        float newX = playerX + (dx * moveSpeed);
        float newY = playerY + (dy * moveSpeed);
        
        // Update player direction
        if (dx > 0) playerDirection = 1;
        else if (dx < 0) playerDirection = 3;
        else if (dy > 0) playerDirection = 2;
        else if (dy < 0) playerDirection = 0;
        
        // Check wall collisions
        if (!checkWallCollision(newX, newY)) {
            playerX = newX;
            playerY = newY;
            
            // Check for exit collision
            checkExitCollision();
            
            updateDisplay();
            shooterView.invalidate();
        }
    }
    
    /**
     * Checks if the player position collides with any walls.
     */
    private boolean checkWallCollision(float newX, float newY) {
        float playerRadius = 15;
        
        if (newX < playerRadius || newY < playerRadius || 
            newX > getResources().getDisplayMetrics().widthPixels - playerRadius ||
            newY > getResources().getDisplayMetrics().heightPixels - playerRadius) {
            return true;
        }
        
        for (float[] wall : walls) {
            float wallX1 = wall[0];
            float wallY1 = wall[1];
            float wallX2 = wall[2];
            float wallY2 = wall[3];
            
            float A = newX - wallX1;
            float B = newY - wallY1;
            float C = wallX2 - wallX1;
            float D = wallY2 - wallY1;
            
            float dot = A * C + B * D;
            float lenSq = C * C + D * D;
            float param = -1;
            
            if (lenSq != 0) param = dot / lenSq;
            
            float xx, yy;
            if (param < 0) {
                xx = wallX1;
                yy = wallY1;
            } else if (param > 1) {
                xx = wallX2;
                yy = wallY2;
            } else {
                xx = wallX1 + param * C;
                yy = wallY1 + param * D;
            }
            
            float dx = newX - xx;
            float dy = newY - yy;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance < playerRadius + 5) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if the player has reached the exit.
     */
    private void checkExitCollision() {
        if (enemiesKilled >= totalEnemies) {
            float playerRadius = 15;
            float dx = playerX - exitX;
            float dy = playerY - exitY;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance < playerRadius + 20) {
                gameCompleted = true;
                completedLevels++;
                currentLevel++;
                totalAttempts++;
                
                // Award points
                awardPoints();
                
                Toast.makeText(this, "🎉 Level completed! +1 point", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    /**
     * Starts enemy AI updates.
     */
    private void startEnemyAI() {
        Handler enemyHandler = new Handler();
        Runnable enemyRunnable = new Runnable() {
            @Override
            public void run() {
                if (!gameCompleted && !gameFailed) {
                    updateEnemyAI();
                    updateProjectiles();
                    checkCollisions();
                    shooterView.invalidate();
                }
                enemyHandler.postDelayed(this, 200); // Update every 200ms
            }
        };
        enemyHandler.post(enemyRunnable);
    }
    
    /**
     * Updates enemy AI behavior.
     */
    private void updateEnemyAI() {
        for (Enemy enemy : enemies) {
            if (!enemy.alive) continue;
            
            // Simple AI: move towards player if not blocked
            float dx = playerX - enemy.x;
            float dy = playerY - enemy.y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance > 0) {
                // Normalize direction
                dx /= distance;
                dy /= distance;
                
                // Try to move towards player
                float moveSpeed = 2;
                float newX = enemy.x + (dx * moveSpeed);
                float newY = enemy.y + (dy * moveSpeed);
                
                // Check wall collision for enemy
                if (!checkWallCollision(newX, newY)) {
                    enemy.x = newX;
                    enemy.y = newY;
                }
            }
            
            // Enemy shooting
            enemy.lastShotTime += 0.2f;
            if (enemy.lastShotTime > 2.0f) { // Shoot every 2 seconds
                enemyShoot(enemy);
                enemy.lastShotTime = 0;
            }
        }
    }
    
    /**
     * Handles enemy shooting.
     */
    private void enemyShoot(Enemy enemy) {
        // Calculate direction to player
        float dx = playerX - enemy.x;
        float dy = playerY - enemy.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            dx /= distance;
            dy /= distance;
            
            // Check if there's a clear line of sight (no walls in between)
            if (hasLineOfSight(enemy.x, enemy.y, playerX, playerY)) {
                Projectile projectile = new Projectile(enemy.x, enemy.y, dx, dy, false);
                enemyProjectiles.add(projectile);
            }
        }
    }
    
    /**
     * Checks if there's a clear line of sight between two points.
     */
    private boolean hasLineOfSight(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        
        if (distance == 0) return true;
        
        dx /= distance;
        dy /= distance;
        
        // Check points along the line
        for (float t = 0; t <= distance; t += 5) {
            float x = x1 + dx * t;
            float y = y1 + dy * t;
            
            // Check if this point collides with any wall
            if (checkWallCollision(x, y)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Updates all projectiles.
     */
    private void updateProjectiles() {
        // Update player projectiles
        for (int i = playerProjectiles.size() - 1; i >= 0; i--) {
            Projectile proj = playerProjectiles.get(i);
            proj.update();
            
            // Remove projectiles that hit walls or go off screen
            if (checkWallCollision(proj.x, proj.y) || 
                proj.x < 0 || proj.x > getResources().getDisplayMetrics().widthPixels ||
                proj.y < 0 || proj.y > getResources().getDisplayMetrics().heightPixels) {
                playerProjectiles.remove(i);
            }
        }
        
        // Update enemy projectiles
        for (int i = enemyProjectiles.size() - 1; i >= 0; i--) {
            Projectile proj = enemyProjectiles.get(i);
            proj.update();
            
            // Remove projectiles that hit walls or go off screen
            if (checkWallCollision(proj.x, proj.y) || 
                proj.x < 0 || proj.x > getResources().getDisplayMetrics().widthPixels ||
                proj.y < 0 || proj.y > getResources().getDisplayMetrics().heightPixels) {
                enemyProjectiles.remove(i);
            }
        }
    }
    
    /**
     * Checks all collisions between projectiles, enemies, and player.
     */
    private void checkCollisions() {
        // Check player projectiles hitting enemies
        for (int i = playerProjectiles.size() - 1; i >= 0; i--) {
            Projectile proj = playerProjectiles.get(i);
            
            for (Enemy enemy : enemies) {
                if (!enemy.alive) continue;
                
                float dx = proj.x - enemy.x;
                float dy = proj.y - enemy.y;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                
                if (distance < 20) { // Hit enemy
                    enemy.health--;
                    if (enemy.health <= 0) {
                        enemy.alive = false;
                        enemiesKilled++;
                        Toast.makeText(this, "Enemy " + enemy.id + " eliminated!", Toast.LENGTH_SHORT).show();
                        
                        if (enemiesKilled >= totalEnemies) {
                            Toast.makeText(this, "All enemies eliminated! Go to exit (🚪)", Toast.LENGTH_SHORT).show();
                        }
                    }
                    
                    playerProjectiles.remove(i);
                    break;
                }
            }
        }
        
        // Check enemy projectiles hitting player
        for (int i = enemyProjectiles.size() - 1; i >= 0; i--) {
            Projectile proj = enemyProjectiles.get(i);
            
            float dx = proj.x - playerX;
            float dy = proj.y - playerY;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance < 20) { // Hit player
                playerLives--;
                enemyProjectiles.remove(i);
                
                Toast.makeText(this, "Player hit! Lives: " + playerLives, Toast.LENGTH_SHORT).show();
                
                if (playerLives <= 0) {
                    gameFailed = true;
                    totalAttempts++;
                    Toast.makeText(this, "Game Over! All lives lost", Toast.LENGTH_LONG).show();
                }
                
                updateDisplay();
            }
        }
    }
    
    /**
     * Awards points to the current user for completing the level.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_SHOOTER, "Level " + currentLevel, 1, 1, 
                "Shooter game - Level " + currentLevel + " completed");
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_SHOOTER, "Level " + currentLevel, 1, 1);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
        }
    }
    
    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        levelTextView.setText("Level: " + currentLevel);
        scoreTextView.setText("Completed: " + completedLevels);
        statsTextView.setText("Attempts: " + totalAttempts + " | Success Rate: " + 
            (totalAttempts > 0 ? (completedLevels * 100 / totalAttempts) : 0) + "%");
        lifeTextView.setText("Lives: " + playerLives);
    }
    
    // Getter methods for ShooterView
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public int getPlayerDirection() { return playerDirection; }
    public float getExitX() { return exitX; }
    public float getExitY() { return exitY; }
    public float[][] getWalls() { return walls; }
    public boolean isGameCompleted() { return gameCompleted; }
    public boolean isGameFailed() { return gameFailed; }
    public boolean isMapFullyVisible() { return mapFullyVisible; }
    public boolean isMapHidden() { return mapHidden; }
    public float getVisibilityRadius() { return visibilityRadius; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<Projectile> getPlayerProjectiles() { return playerProjectiles; }
    public List<Projectile> getEnemyProjectiles() { return enemyProjectiles; }
    public int getEnemiesKilled() { return enemiesKilled; }
    public int getTotalEnemies() { return totalEnemies; }
    public int getPlayerLives() { return playerLives; }
    
    /**
     * Called when the activity is being destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Stop any ongoing movement
        stopContinuousMovement();
        
        // Clean up movement handler
        if (movementHandler != null) {
            movementHandler.removeCallbacks(movementRunnable);
        }
        
        rewardsEngine.shutdown();
    }
} 