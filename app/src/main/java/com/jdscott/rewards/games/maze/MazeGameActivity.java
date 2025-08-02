package com.jdscott.rewards.games.maze;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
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

import java.util.Random;

/**
 * Maze Game Activity for Children's Rewards App
 * 
 * This activity provides an interactive maze game where players can select their character
 * (Square, Circle, Triangle) and navigate through auto-generated mazes. Players start at
 * point A, reach the center (point B), then exit to point C to earn 1 point.
 * 
 * Features include:
 * - Player selection (Square, Circle, Triangle)
 * - Auto-generated mazes with different layouts
 * - Three-stage completion (A -> B -> C)
 * - Point system (1 point per completed maze)
 * - Touch-based navigation
 * - Visual feedback and animations
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class MazeGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for maze generation */
    private Random random;
    
    // UI Components
    private MazeView mazeView;
    private TextView levelTextView;
    private TextView scoreTextView;
    private TextView statsTextView;
    private Button playerSelectButton;
    private Button newMazeButton;
    private Button upButton;
    private Button downButton;
    private Button leftButton;
    private Button rightButton;
    
    // Game State
    private int currentLevel = 1;
    private int completedMazes = 0;
    private int totalAttempts = 0;
    private String currentPlayer = "Square";
    private boolean mazeCompleted = false;
    
    // Player position and maze state
    private float playerX = 50;
    private float playerY = 50;
    private float targetX = 400;
    private float targetY = 300;
    private float exitX = 750;
    private float exitY = 550;
    private int gameStage = 0; // 0: A->B, 1: B->C, 2: completed
    
    // Maze walls (simplified for demo)
    private float[][] walls = new float[0][0];
    
    // Cell size for maze scaling
    private int cellSize = 30;
    
    /**
     * Called when the activity is first created.
     * Initializes the game components and sets up the UI.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maze_game);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();

        initializeViews();
        setupButtons();
        generateNewMaze();
        updateDisplay();
    }

    /**
     * Initializes all UI components and sets up their references.
     */
    private void initializeViews() {
        mazeView = findViewById(R.id.maze_view);
        levelTextView = findViewById(R.id.tv_level);
        scoreTextView = findViewById(R.id.tv_score);
        statsTextView = findViewById(R.id.tv_stats);
        playerSelectButton = findViewById(R.id.btn_player_select);
        newMazeButton = findViewById(R.id.btn_new_maze);
        upButton = findViewById(R.id.btn_up);
        downButton = findViewById(R.id.btn_down);
        leftButton = findViewById(R.id.btn_left);
        rightButton = findViewById(R.id.btn_right);
        
        // Set up maze view
        mazeView.setGameActivity(this);
    }

    /**
     * Sets up click listeners for all interactive buttons.
     */
    private void setupButtons() {
        playerSelectButton.setOnClickListener(v -> showPlayerSelectionDialog());
        newMazeButton.setOnClickListener(v -> generateNewMaze());
        
        // Set up directional button listeners
        upButton.setOnClickListener(v -> movePlayer(0, -1));
        downButton.setOnClickListener(v -> movePlayer(0, 1));
        leftButton.setOnClickListener(v -> movePlayer(-1, 0));
        rightButton.setOnClickListener(v -> movePlayer(1, 0));
    }

    /**
     * Shows a dialog for selecting player character.
     */
    private void showPlayerSelectionDialog() {
        String[] players = {"Square", "Circle", "Triangle"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Your Player")
                .setItems(players, (dialog, which) -> {
                    currentPlayer = players[which];
                    playerSelectButton.setText("Player: " + currentPlayer);
                    mazeView.invalidate(); // Redraw with new player
                })
                .show();
    }

    /**
     * Generates a new maze with random layout and resets player position.
     */
    private void generateNewMaze() {
        // Reset game state
        mazeCompleted = false;
        gameStage = 0;
        playerX = 50;
        playerY = 50;
        
        // Generate target positions within the new maze structure
        int mazeWidth = 21;
        int mazeHeight = 21;
        
        // Center target (Point B) - place in middle of maze
        int centerRow = mazeHeight / 2;
        int centerCol = mazeWidth / 2;
        targetX = centerCol * cellSize + cellSize / 2;
        targetY = centerRow * cellSize + cellSize / 2;
        
        // Exit target (Point C) - place near bottom-right
        int exitRow = mazeHeight - 3;
        int exitCol = mazeWidth - 3;
        exitX = exitCol * cellSize + cellSize / 2;
        exitY = exitRow * cellSize + cellSize / 2;
        
        // Generate random walls (simplified)
        generateWalls();
        
        // Update display
        updateDisplay();
        mazeView.invalidate();
        
        Toast.makeText(this, "New maze generated! Navigate to the center (⭐)", Toast.LENGTH_SHORT).show();
    }

    /**
     * Generates a proper maze structure using the provided algorithm.
     */
    private void generateWalls() {
        // Create a proper maze using the provided algorithm
        int mazeWidth = 21; // Odd number for proper maze generation
        int mazeHeight = 21;
        
        // Calculate cell size to fit screen
        int screenWidth = getResources().getDisplayMetrics().widthPixels - 100; // Account for padding
        int screenHeight = getResources().getDisplayMetrics().heightPixels - 300; // Account for UI elements
        int cellSize = Math.min(screenWidth / mazeWidth, screenHeight / mazeHeight);
        
        // Generate the maze using the provided algorithm
        char[][] mazeGrid = generateMazeGrid(mazeWidth, mazeHeight);
        
        // Convert maze grid to wall coordinates
        java.util.List<float[]> wallList = new java.util.ArrayList<>();
        
        for (int y = 0; y < mazeHeight; y++) {
            for (int x = 0; x < mazeWidth; x++) {
                if (mazeGrid[y][x] == '#') {
                    // This is a wall, add it to our wall list
                    float x1 = x * cellSize;
                    float y1 = y * cellSize;
                    float x2 = (x + 1) * cellSize;
                    float y2 = (y + 1) * cellSize;
                    
                    // Add horizontal wall line
                    wallList.add(new float[]{x1, y1, x2, y1});
                    // Add vertical wall line
                    wallList.add(new float[]{x1, y1, x1, y2});
                    // Add top-right corner
                    wallList.add(new float[]{x2, y1, x2, y2});
                    // Add bottom-left corner
                    wallList.add(new float[]{x1, y2, x2, y2});
                }
            }
        }
        
        // Convert to array
        walls = wallList.toArray(new float[0][4]);
        
        // Store cell size for target positioning
        this.cellSize = cellSize;
    }
    
    /**
     * Generates a maze grid using the provided algorithm.
     */
    private char[][] generateMazeGrid(int width, int height) {
        // Ensure odd dimensions
        width = width % 2 == 0 ? width + 1 : width;
        height = height % 2 == 0 ? height + 1 : height;
        
        char[][] maze = new char[height][width];
        boolean[][] visited = new boolean[height][width];
        
        // Initialize maze with walls
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                maze[y][x] = '#';
            }
        }
        
        // Generate maze starting from (1, 1)
        generateMazeRecursive(maze, visited, 1, 1);
        
        return maze;
    }
    
    /**
     * Recursive maze generation using depth-first search.
     */
    private void generateMazeRecursive(char[][] maze, boolean[][] visited, int x, int y) {
        visited[y][x] = true;
        maze[y][x] = ' ';
        
        // Directions: up, down, left, right (with 2-step increments)
        int[][] directions = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        
        // Shuffle directions for randomness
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
                // Carve path between current cell and new cell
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
     * 
     * @param x Touch X coordinate
     * @param y Touch Y coordinate
     */
    public void handlePlayerMove(float x, float y) {
        if (mazeCompleted) return;
        
        // Simple movement - move towards touch point
        float dx = x - playerX;
        float dy = y - playerY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            float moveSpeed = 20;
            float moveX = (dx / distance) * moveSpeed;
            float moveY = (dy / distance) * moveSpeed;
            
            // Check wall collisions
            if (!checkWallCollision(playerX + moveX, playerY + moveY)) {
                playerX += moveX;
                playerY += moveY;
            }
        }
        
        // Check for target/exit collision
        checkTargetCollision();
        
        // Redraw
        mazeView.invalidate();
    }
    
    /**
     * Handles directional button movement.
     * 
     * @param dx X direction (-1 for left, 1 for right, 0 for no change)
     * @param dy Y direction (-1 for up, 1 for down, 0 for no change)
     */
    private void movePlayer(int dx, int dy) {
        if (mazeCompleted) return;
        
        float moveSpeed = cellSize / 2; // Move half a cell at a time
        float newX = playerX + (dx * moveSpeed);
        float newY = playerY + (dy * moveSpeed);
        
        // Check wall collisions
        if (!checkWallCollision(newX, newY)) {
            playerX = newX;
            playerY = newY;
            
            // Check for target/exit collision
            checkTargetCollision();
            
            // Redraw
            mazeView.invalidate();
        }
    }

    /**
     * Checks if the player position collides with any walls.
     * 
     * @param newX New X position
     * @param newY New Y position
     * @return true if collision detected, false otherwise
     */
    private boolean checkWallCollision(float newX, float newY) {
        float playerRadius = 15;
        
        for (float[] wall : walls) {
            // Simple circle-line collision detection
            float wallX1 = wall[0];
            float wallY1 = wall[1];
            float wallX2 = wall[2];
            float wallY2 = wall[3];
            
            // Calculate distance from point to line segment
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
     * Checks if the player has reached the target or exit.
     */
    private void checkTargetCollision() {
        float playerRadius = 15;
        
        if (gameStage == 0) {
            // Check if reached center (target B)
            float dx = playerX - targetX;
            float dy = playerY - targetY;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance < playerRadius + 20) {
                gameStage = 1;
                Toast.makeText(this, "Great! Now navigate to the exit (🚪)", Toast.LENGTH_SHORT).show();
            }
        } else if (gameStage == 1) {
            // Check if reached exit (target C)
            float dx = playerX - exitX;
            float dy = playerY - exitY;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            
            if (distance < playerRadius + 20) {
                gameStage = 2;
                mazeCompleted = true;
                completedMazes++;
                currentLevel++;
                totalAttempts++;
                
                // Award points
                awardPoints();
                
                Toast.makeText(this, "🎉 Maze completed! +1 point", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Awards points to the current user for completing the maze.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_MAZE, "Level " + currentLevel, 1, 1, 
                "Maze game - Level " + currentLevel + " completed");
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_MAZE, "Level " + currentLevel, 1, 1);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
        }
    }

    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        levelTextView.setText("Level: " + currentLevel);
        scoreTextView.setText("Completed: " + completedMazes);
        statsTextView.setText("Attempts: " + totalAttempts + " | Success Rate: " + 
            (totalAttempts > 0 ? (completedMazes * 100 / totalAttempts) : 0) + "%");
    }

    // Getter methods for MazeView
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public String getCurrentPlayer() { return currentPlayer; }
    public float getTargetX() { return targetX; }
    public float getTargetY() { return targetY; }
    public float getExitX() { return exitX; }
    public float getExitY() { return exitY; }
    public float[][] getWalls() { return walls; }
    public int getGameStage() { return gameStage; }
    public boolean isMazeCompleted() { return mazeCompleted; }

    /**
     * Called when the activity is being destroyed.
     * Cleans up resources and shuts down the rewards engine.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        rewardsEngine.shutdown();
    }
} 