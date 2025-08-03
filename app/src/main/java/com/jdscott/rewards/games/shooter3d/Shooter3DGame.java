package com.jdscott.rewards.games.shooter3d;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

import java.util.Random;

/**
 * Simplified 3D Shooter Game using LibGDX
 * 
 * This class implements a basic 3D maze shooter with simplified features.
 * Focuses on core functionality without complex LibGDX features.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class Shooter3DGame extends ApplicationAdapter implements Disposable {
    
    /** Reference to the Android activity for callbacks */
    private Shooter3DGameActivity activity;
    
    /** Camera and input controller for FPS-style movement */
    public PerspectiveCamera camera;
    public CameraInputController cameraController;
    
    /** Rendering components */
    public ModelBatch modelBatch;
    public Environment environment;
    
    /** Game objects */
    public Array<ModelInstance> mazeWalls;
    public Array<ModelInstance> enemies;
    public ModelInstance floorInstance;
    public ModelInstance playerInstance;
    
    /** 3D Models */
    public Model wallModel;
    public Model floorModel;
    public Model enemyModel;
    public Model playerModel;
    
    /** Game state */
    private boolean isPaused = false;
    private Vector3 playerPosition;
    private Vector3 playerDirection;
    private float playerSpeed = 5.0f;
    private float mouseSensitivity = 0.5f;
    
    /** Maze generation */
    private int mazeSize = 10;
    private boolean[][] mazeGrid;
    private Random random;
    
    /**
     * Constructor with activity reference.
     */
    public Shooter3DGame(Shooter3DGameActivity activity) {
        this.activity = activity;
        this.playerPosition = new Vector3(0, 1, 0);
        this.playerDirection = new Vector3(0, 0, -1);
        this.random = new Random();
    }
    
    /**
     * Initializes the game and creates the 3D world.
     */
    @Override
    public void create() {
        // Initialize rendering components
        modelBatch = new ModelBatch();
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));
        
        // Setup camera
        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(playerPosition);
        camera.lookAt(playerPosition.x + playerDirection.x, playerPosition.y, playerPosition.z + playerDirection.z);
        camera.near = 0.1f;
        camera.far = 100f;
        camera.update();
        
        // Setup input controller
        cameraController = new CameraInputController(camera);
        Gdx.input.setInputProcessor(cameraController);
        
        // Create 3D models
        createModels();
        
        // Generate maze
        generateMaze();
        
        // Initialize arrays
        enemies = new Array<>();
    }
    
    /**
     * Creates all 3D models used in the game.
     */
    private void createModels() {
        ModelBuilder modelBuilder = new ModelBuilder();
        
        // Create wall model (gray box)
        wallModel = modelBuilder.createBox(1f, 2f, 1f,
                new Material(ColorAttribute.createDiffuse(0.5f, 0.5f, 0.5f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        // Create floor model (dark gray)
        floorModel = modelBuilder.createBox(mazeSize * 2, 0.1f, mazeSize * 2,
                new Material(ColorAttribute.createDiffuse(0.3f, 0.3f, 0.3f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        // Create enemy model (red sphere)
        enemyModel = modelBuilder.createSphere(0.5f, 0.5f, 0.5f, 8, 8,
                new Material(ColorAttribute.createDiffuse(1f, 0f, 0f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        // Create player model (blue cube)
        playerModel = modelBuilder.createBox(0.5f, 1f, 0.5f,
                new Material(ColorAttribute.createDiffuse(0f, 0f, 1f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        // Create floor instance
        floorInstance = new ModelInstance(floorModel);
        floorInstance.transform.setToTranslation(0, -0.5f, 0);
        
        // Create player instance
        playerInstance = new ModelInstance(playerModel);
        playerInstance.transform.setToTranslation(playerPosition);
    }
    
    /**
     * Generates a random maze using depth-first search.
     */
    private void generateMaze() {
        mazeGrid = new boolean[mazeSize][mazeSize];
        mazeWalls = new Array<>();
        
        // Initialize maze with walls
        for (int x = 0; x < mazeSize; x++) {
            for (int z = 0; z < mazeSize; z++) {
                mazeGrid[x][z] = true; // Wall
            }
        }
        
        // Generate maze using recursive backtracking
        generateMazeRecursive(1, 1);
        
        // Create wall instances
        for (int x = 0; x < mazeSize; x++) {
            for (int z = 0; z < mazeSize; z++) {
                if (mazeGrid[x][z]) {
                    ModelInstance wall = new ModelInstance(wallModel);
                    wall.transform.setToTranslation(x - mazeSize/2, 1f, z - mazeSize/2);
                    mazeWalls.add(wall);
                }
            }
        }
        
        // Place enemies randomly
        placeEnemies();
    }
    
    /**
     * Recursive maze generation using depth-first search.
     */
    private void generateMazeRecursive(int x, int z) {
        mazeGrid[x][z] = false; // Path
        
        // Define directions: up, right, down, left
        int[][] directions = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};
        
        // Shuffle directions
        for (int i = directions.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] temp = directions[i];
            directions[i] = directions[j];
            directions[j] = temp;
        }
        
        // Try each direction
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int nz = z + dir[1];
            
            if (nx > 0 && nx < mazeSize - 1 && nz > 0 && nz < mazeSize - 1 && mazeGrid[nx][nz]) {
                // Carve path
                mazeGrid[x + dir[0]/2][z + dir[1]/2] = false;
                generateMazeRecursive(nx, nz);
            }
        }
    }
    
    /**
     * Places enemies at random positions in the maze.
     */
    private void placeEnemies() {
        int enemyCount = 3;
        if (activity != null) {
            enemyCount = 3 + activity.getCurrentLevel() / 5; // More enemies at higher levels
        }
        
        for (int i = 0; i < enemyCount; i++) {
            int x, z;
            do {
                x = random.nextInt(mazeSize - 2) + 1;
                z = random.nextInt(mazeSize - 2) + 1;
            } while (mazeGrid[x][z] || (x == 1 && z == 1)); // Don't place on walls or start
                
            ModelInstance enemy = new ModelInstance(enemyModel);
            enemy.transform.setToTranslation(x - mazeSize/2, 0.5f, z - mazeSize/2);
            enemies.add(enemy);
        }
    }
    
    /**
     * Main render loop.
     */
    @Override
    public void render() {
        if (isPaused) return;
        
        // Handle input
        handleInput();
        
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        
        // Render 3D scene
        modelBatch.begin(camera);
        
        // Render floor
        modelBatch.render(floorInstance, environment);
        
        // Render walls
        for (ModelInstance wall : mazeWalls) {
            modelBatch.render(wall, environment);
        }
        
        // Render enemies
        for (ModelInstance enemy : enemies) {
            modelBatch.render(enemy, environment);
        }
        
        // Render player
        modelBatch.render(playerInstance, environment);
        
        modelBatch.end();
    }
    
    /**
     * Handles user input for movement.
     */
    private void handleInput() {
        float deltaTime = Gdx.graphics.getDeltaTime();
        
        // Movement
        Vector3 moveDirection = new Vector3();
        
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            moveDirection.add(playerDirection);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            moveDirection.sub(playerDirection);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            moveDirection.add(playerDirection.cpy().rotate(Vector3.Y, 90));
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            moveDirection.sub(playerDirection.cpy().rotate(Vector3.Y, 90));
        }
        
        // Normalize and apply movement
        if (moveDirection.len() > 0) {
            moveDirection.nor().scl(playerSpeed * deltaTime);
            Vector3 newPosition = playerPosition.cpy().add(moveDirection);
            
            // Check collision before moving
            if (!checkCollision(newPosition)) {
                playerPosition.set(newPosition);
                playerInstance.transform.setToTranslation(playerPosition);
                camera.position.set(playerPosition);
                camera.lookAt(playerPosition.x + playerDirection.x, playerPosition.y, playerPosition.z + playerDirection.z);
                camera.update();
            }
        }
        
        // Mouse look (for desktop)
        if (Gdx.input.isTouched()) {
            float mouseX = Gdx.input.getDeltaX() * mouseSensitivity;
            
            // Rotate player direction
            playerDirection.rotate(Vector3.Y, -mouseX);
            
            // Update camera
            camera.lookAt(playerPosition.x + playerDirection.x, playerPosition.y, playerPosition.z + playerDirection.z);
            camera.update();
        }
    }
    
    /**
     * Checks for collision with walls.
     */
    private boolean checkCollision(Vector3 position) {
        // Simple collision check with maze grid
        int gridX = (int)(position.x + mazeSize/2);
        int gridZ = (int)(position.z + mazeSize/2);
        
        if (gridX < 0 || gridX >= mazeSize || gridZ < 0 || gridZ >= mazeSize) {
            return true; // Out of bounds
        }
        
        return mazeGrid[gridX][gridZ]; // Wall collision
    }
    
    /**
     * Sets the pause state of the game.
     */
    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }
    
    /**
     * Pauses the game.
     */
    public void pause() {
        setPaused(true);
    }
    
    /**
     * Resumes the game.
     */
    public void resume() {
        setPaused(false);
    }
    
    /**
     * Disposes of all resources.
     */
    @Override
    public void dispose() {
        if (modelBatch != null) {
            modelBatch.dispose();
        }
        if (wallModel != null) {
            wallModel.dispose();
        }
        if (floorModel != null) {
            floorModel.dispose();
        }
        if (enemyModel != null) {
            enemyModel.dispose();
        }
        if (playerModel != null) {
            playerModel.dispose();
        }
    }
} 