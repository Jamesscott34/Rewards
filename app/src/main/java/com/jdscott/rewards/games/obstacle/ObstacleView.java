package com.jdscott.rewards.games.obstacle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.List;

/**
 * Enhanced Custom View for rendering the Obstacle Game
 * 
 * This view handles all the visual rendering of the game including:
 * - Enhanced player character with better physics
 * - Improved obstacles with better collision detection
 * - Enhanced touch controls with screen area detection
 * - Speed display and visual feedback
 * - Game over state handling
 * 
 * @author Development Team
 * @version 2.0.0
 * @since 2024
 */
public class ObstacleView extends View {
    
    /** Reference to the game activity for accessing game state */
    private ObstacleGameActivity gameActivity;
    
    /** Paint objects for drawing */
    private Paint playerPaint;
    private Paint obstaclePaint;
    private Paint groundPaint;
    private Paint backgroundPaint;
    private Paint textPaint;
    
    /**
     * Constructor for programmatic creation
     */
    public ObstacleView(Context context) {
        super(context);
        init();
    }
    
    /**
     * Constructor for XML inflation
     */
    public ObstacleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    /**
     * Constructor with style attributes
     */
    public ObstacleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    /**
     * Initializes the view with paint objects and settings
     */
    private void init() {
        // Initialize paint objects
        playerPaint = new Paint();
        playerPaint.setColor(Color.GREEN);
        playerPaint.setStyle(Paint.Style.FILL);
        playerPaint.setAntiAlias(true);
        
        obstaclePaint = new Paint();
        obstaclePaint.setColor(Color.RED);
        obstaclePaint.setStyle(Paint.Style.FILL);
        obstaclePaint.setAntiAlias(true);
        
        groundPaint = new Paint();
        groundPaint.setColor(Color.BROWN);
        groundPaint.setStyle(Paint.Style.FILL);
        groundPaint.setAntiAlias(true);
        
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.SKYBLUE);
        backgroundPaint.setStyle(Paint.Style.FILL);
        backgroundPaint.setAntiAlias(true);
        
        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setAntiAlias(true);
    }
    
    /**
     * Sets the reference to the game activity
     */
    public void setGameActivity(ObstacleGameActivity activity) {
        this.gameActivity = activity;
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (gameActivity == null) return;
        
        // Draw background
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Draw ground
        float groundY = gameActivity.getGroundY();
        canvas.drawRect(0, groundY, getWidth(), getHeight(), groundPaint);
        
        // Draw player
        drawPlayer(canvas);
        
        // Draw obstacles
        drawObstacles(canvas);
        
        // Draw UI elements
        drawUI(canvas);
    }
    
    /**
     * Draws the enhanced player character
     */
    private void drawPlayer(Canvas canvas) {
        ObstacleGameActivity.Player player = gameActivity.getPlayer();
        if (player == null) return;
        
        float playerX = player.getX();
        float playerY = player.getY();
        int playerWidth = player.getWidth();
        int playerHeight = player.getHeight();
        
        // Draw player as a green square
        RectF playerRect = new RectF(playerX, playerY, playerX + playerWidth, playerY + playerHeight);
        canvas.drawRect(playerRect, playerPaint);
        
        // Add a simple face to make it more appealing
        Paint facePaint = new Paint();
        facePaint.setColor(Color.WHITE);
        facePaint.setStyle(Paint.Style.FILL);
        
        // Eyes
        float eyeSize = playerWidth * 0.2f;
        canvas.drawCircle(playerX + playerWidth * 0.3f, playerY + playerHeight * 0.3f, eyeSize, facePaint);
        canvas.drawCircle(playerX + playerWidth * 0.7f, playerY + playerHeight * 0.3f, eyeSize, facePaint);
        
        // Mouth
        Paint mouthPaint = new Paint();
        mouthPaint.setColor(Color.BLACK);
        mouthPaint.setStyle(Paint.Style.STROKE);
        mouthPaint.setStrokeWidth(2);
        
        float mouthY = playerY + playerHeight * 0.7f;
        canvas.drawLine(playerX + playerWidth * 0.3f, mouthY, 
                       playerX + playerWidth * 0.7f, mouthY, mouthPaint);
        
        // Draw jumps remaining indicator
        Paint jumpPaint = new Paint();
        jumpPaint.setColor(Color.YELLOW);
        jumpPaint.setStyle(Paint.Style.FILL);
        
        for (int i = 0; i < player.getJumpsLeft(); i++) {
            float jumpX = playerX + (i * 15);
            canvas.drawCircle(jumpX, playerY - 20, 5, jumpPaint);
        }
    }
    
    /**
     * Draws all active obstacles
     */
    private void drawObstacles(Canvas canvas) {
        List<ObstacleGameActivity.Obstacle> obstacles = gameActivity.getObstacles();
        
        for (ObstacleGameActivity.Obstacle obstacle : obstacles) {
            if (obstacle.active) {
                RectF obstacleRect = new RectF(obstacle.x, obstacle.y, 
                                              obstacle.x + obstacle.width, 
                                              obstacle.y + obstacle.height);
                canvas.drawRect(obstacleRect, obstaclePaint);
                
                // Add some visual detail to obstacles
                Paint detailPaint = new Paint();
                detailPaint.setColor(Color.DKGRAY);
                detailPaint.setStyle(Paint.Style.STROKE);
                detailPaint.setStrokeWidth(2);
                
                // Draw border
                canvas.drawRect(obstacleRect, detailPaint);
                
                // Draw some lines to make it look more interesting
                float centerX = obstacle.x + obstacle.width / 2;
                float centerY = obstacle.y + obstacle.height / 2;
                
                Paint linePaint = new Paint();
                linePaint.setColor(Color.WHITE);
                linePaint.setStyle(Paint.Style.STROKE);
                linePaint.setStrokeWidth(1);
                
                // Vertical line
                canvas.drawLine(centerX, obstacle.y, centerX, obstacle.y + obstacle.height, linePaint);
                
                // Horizontal line
                canvas.drawLine(obstacle.x, centerY, obstacle.x + obstacle.width, centerY, linePaint);
            }
        }
    }
    
    /**
     * Draws UI elements like speed and game over
     */
    private void drawUI(Canvas canvas) {
        ObstacleGameActivity.Player player = gameActivity.getPlayer();
        if (player == null) return;
        
        // Draw speed indicator
        canvas.drawText("Speed: " + player.getSpeed(), 50, 80, textPaint);
        
        // Draw game over if player is dead
        if (gameActivity.isPlayerDead()) {
            Paint gameOverPaint = new Paint();
            gameOverPaint.setColor(Color.RED);
            gameOverPaint.setTextSize(80);
            gameOverPaint.setAntiAlias(true);
            canvas.drawText("Game Over", getWidth() / 2f - 150, getHeight() / 2f, gameOverPaint);
        }
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameActivity == null || !gameActivity.isGameActive()) {
            return super.onTouchEvent(event);
        }
        
        float x = event.getX();
        float y = event.getY();
        
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // Enhanced touch controls with screen area detection
            if (x < getWidth() / 3) {
                // Left third of screen - slow down
                gameActivity.moveLeft();
            } else if (x > 2 * getWidth() / 3) {
                // Right third of screen - speed up
                gameActivity.moveRight();
            } else {
                // Middle third of screen - jump
                gameActivity.jump();
            }
        }
        
        return true;
    }
} 