package com.jdscott.rewards.games.maze;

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
 * Maze Game Activity for Children's Rewards App
 * 
 * This activity provides an interactive maze game where players can select their character
 * (Square, Circle, Triangle) and navigate through auto-generated mazes. Players start at
 * point A, reach objectives, then exit to point C to earn 1 point.
 * 
 * Features include:
 * - Player selection (Square, Circle, Triangle)
 * - Auto-generated mazes with different layouts
 * - Multiple objectives that must be collected
 * - Dynamic map visibility (fog of war)
 * - Three-stage completion (A -> Objectives -> C)
 * - Point system (1 point per completed maze)
 * - Touch-based navigation
 * - Visual feedback and animations
 * 
 * @author Development Team
 * @version 2.0.0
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
    private TextView objectivesTextView;
    private Button playerSelectButton;
    private Button newMazeButton;
    private Button upButton;
    private Button downButton;
    private Button leftButton;
    private Button rightButton;
    
    // Continuous movement variables
    private boolean isMoving = false;
    private int currentMoveDirectionX = 0;
    private int currentMoveDirectionY = 0;
    private android.os.Handler movementHandler;
    private Runnable movementRunnable;
    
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
    private int gameStage = 0; // 0: A->Objectives, 1: Objectives->C, 2: completed
    
    // Objectives system
    private List<Objective> objectives;
    private int objectivesCollected = 0;
    private int totalObjectives = 2; // Start with 2 objectives
    
    // Map visibility system
    private boolean mapFullyVisible = true;
    private boolean mapHidden = false;
    private float visibilityRadius = 200; // Radius around player where map is visible
    
    // Maze walls (simplified for demo)
    private float[][] walls = new float[0][0];
    
    // Cell size for maze scaling
    private int cellSize = 30;
    
    // Maze grid for positioning
    private char[][] mazeGrid;
    
    /**
     * Represents an objective that the player must collect.
     */
    public static class Objective {
        public float x, y;
        public boolean collected;
        public int id;
        
        public Objective(float x, float y, int id) {
            this.x = x;
            this.y = y;
            this.collected = false;
            this.id = id;
        }
    }
    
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
        objectives = new ArrayList<>();
        
        // Initialize movement system
        movementHandler = new Handler();
        movementRunnable = new Runnable() {
            @Override
            public void run() {
                if (isMoving && !mazeCompleted) {
                    movePlayer(currentMoveDirectionX, currentMoveDirectionY);
                    movementHandler.postDelayed(this, 100); // Move every 100ms
                }
            }
        };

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
        objectivesTextView = findViewById(R.id.tv_objectives);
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
        
        // Set up directional button listeners with continuous movement
        setupDirectionalButton(upButton, 0, -1);
        setupDirectionalButton(downButton, 0, 1);
        setupDirectionalButton(leftButton, -1, 0);
        setupDirectionalButton(rightButton, 1, 0);
    }
    
    /**
     * Sets up a directional button with continuous movement on long press.
     * 
     * @param button The button to set up
     * @param dx X direction (-1 for left, 1 for right, 0 for no change)
     * @param dy Y direction (-1 for up, 1 for down, 0 for no change)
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
            return true; // Consume the long press event
        });
        
        // Stop movement when button is released
        button.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                stopContinuousMovement();
            }
            return false; // Don't consume the touch event
        });
    }
    
    /**
     * Starts continuous movement in the specified direction.
     * 
     * @param dx X direction
     * @param dy Y direction
     */
    private void startContinuousMovement(int dx, int dy) {
        if (mazeCompleted) return;
        
        isMoving = true;
        currentMoveDirectionX = dx;
        currentMoveDirectionY = dy;
        
        // Start the movement loop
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
        objectivesCollected = 0;
        
        // Update objectives count based on level
        updateObjectivesCount();
        
        // Update map visibility based on level
        updateMapVisibility();
        
        // Generate the maze first
        generateWalls();
        
        // Now place player and targets in valid positions
        placePlayerAndTargets();
        
        // Generate objectives
        generateObjectives();
        
        // Update display
        updateDisplay();
        mazeView.invalidate();
        
        String objectiveText = totalObjectives == 1 ? "objective" : "objectives";
        Toast.makeText(this, "New maze generated! Collect " + totalObjectives + " " + objectiveText + " (⭐)", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Updates the number of objectives based on the current level.
     */
    private void updateObjectivesCount() {
        if (currentLevel >= 20) {
            totalObjectives = 3; // 3 objectives after level 20
        } else {
            totalObjectives = 2; // 2 objectives initially
        }
    }
    
    /**
     * Updates map visibility based on the current level.
     */
    private void updateMapVisibility() {
        if (currentLevel % 10 == 0) {
            // Every 10 levels: map disappears behind player
            mapHidden = true;
            mapFullyVisible = false;
        } else if (currentLevel % 5 == 0) {
            // Every 5 levels: sections of map are covered
            mapHidden = false;
            mapFullyVisible = false;
        } else {
            // Normal visibility
            mapHidden = false;
            mapFullyVisible = true;
        }
    }
    
    /**
     * Places player and targets in valid maze positions (not on walls).
     */
    private void placePlayerAndTargets() {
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
        
        // Find valid position for center target (middle area)
        boolean targetPlaced = false;
        for (int y = mazeHeight / 3; y < 2 * mazeHeight / 3; y++) {
            for (int x = mazeWidth / 3; x < 2 * mazeWidth / 3; x++) {
                if (mazeGrid[y][x] == ' ') {
                    targetX = x * cellSize + cellSize / 2;
                    targetY = y * cellSize + cellSize / 2;
                    targetPlaced = true;
                    break;
                }
            }
            if (targetPlaced) break;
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
     * Generates objectives at random positions in the maze.
     */
    private void generateObjectives() {
        objectives.clear();
        
        int mazeWidth = mazeGrid[0].length;
        int mazeHeight = mazeGrid.length;
        
        for (int i = 0; i < totalObjectives; i++) {
            // Generate random position for objective
            int row, col;
            boolean validPosition = false;
            
            do {
                row = random.nextInt(mazeHeight - 2) + 1; // Avoid edges
                col = random.nextInt(mazeWidth - 2) + 1;
                
                // Check if position is on a wall
                if (mazeGrid[row][col] != ' ') {
                    continue;
                }
                
                // Check if position is not too close to player start
                float objX = col * cellSize + cellSize / 2;
                float objY = row * cellSize + cellSize / 2;
                float distanceFromStart = (float) Math.sqrt(
                    Math.pow(objX - playerX, 2) + Math.pow(objY - playerY, 2)
                );
                
                validPosition = distanceFromStart > 100; // At least 100 pixels from start
                
                // Also check distance from other objectives
                for (Objective existing : objectives) {
                    float distanceFromExisting = (float) Math.sqrt(
                        Math.pow(objX - existing.x, 2) + Math.pow(objY - existing.y, 2)
                    );
                    if (distanceFromExisting < 80) {
                        validPosition = false;
                        break;
                    }
                }
                
            } while (!validPosition);
            
            float objX = col * cellSize + cellSize / 2;
            float objY = row * cellSize + cellSize / 2;
            
            objectives.add(new Objective(objX, objY, i + 1));
        }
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
        mazeGrid = generateMazeGrid(mazeWidth, mazeHeight);
        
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
                
                // Check for target/exit collision
                checkTargetCollision();
                
                // Update display and redraw
                updateDisplay();
                mazeView.invalidate();
            }
        }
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
            
            // Update display and redraw
            updateDisplay();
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
        
        // Check if player is within maze bounds
        if (newX < playerRadius || newY < playerRadius || 
            newX > getResources().getDisplayMetrics().widthPixels - playerRadius ||
            newY > getResources().getDisplayMetrics().heightPixels - playerRadius) {
            return true;
        }
        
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
     * Checks if the player has reached objectives, target, or exit.
     */
    private void checkTargetCollision() {
        float playerRadius = 15;
        
        if (gameStage == 0) {
            // Check if reached objectives
            for (Objective obj : objectives) {
                if (!obj.collected) {
                    float dx = playerX - obj.x;
                    float dy = playerY - obj.y;
                    float distance = (float) Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance < playerRadius + 20) {
                        obj.collected = true;
                        objectivesCollected++;
                        Toast.makeText(this, "⭐ Objective " + obj.id + " collected!", Toast.LENGTH_SHORT).show();
                        
                        // Check if all objectives are collected
                        if (objectivesCollected >= totalObjectives) {
                            gameStage = 1;
                            Toast.makeText(this, "All objectives collected! Now navigate to the exit (🚪)", Toast.LENGTH_SHORT).show();
                        }
                        
                        updateDisplay();
                        mazeView.invalidate();
                        return;
                    }
                }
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
        
        // Update objectives display
        StringBuilder objectivesText = new StringBuilder("Objectives: ");
        for (Objective obj : objectives) {
            objectivesText.append(obj.id).append(" (").append(obj.collected ? "Collected" : "Pending").append("), ");
        }
        objectivesTextView.setText(objectivesText.toString());
        
        // Update player position display for debugging
        if (statsTextView != null) {
            statsTextView.setText("Attempts: " + totalAttempts + " | Success Rate: " + 
                (totalAttempts > 0 ? (completedMazes * 100 / totalAttempts) : 0) + "% | Player: (" + 
                (int)playerX + ", " + (int)playerY + ")");
        }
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
    public boolean isMapFullyVisible() { return mapFullyVisible; }
    public boolean isMapHidden() { return mapHidden; }
    public float getVisibilityRadius() { return visibilityRadius; }
    public List<Objective> getObjectives() { return objectives; }
    public int getObjectivesCollected() { return objectivesCollected; }
    public int getTotalObjectives() { return totalObjectives; }

    /**
     * Called when the activity is being destroyed.
     * Cleans up resources and shuts down the rewards engine.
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