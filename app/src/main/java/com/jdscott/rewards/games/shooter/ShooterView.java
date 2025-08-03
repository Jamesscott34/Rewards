package com.jdscott.rewards.games.shooter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.List;

/**
 * Custom View for rendering the shooter game.
 * Handles drawing of player, enemies, projectiles, walls, and touch input.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class ShooterView extends View {
    
    /** Reference to the game activity for accessing game state */
    private ShooterGameActivity gameActivity;
    
    /** Paint objects for different drawing elements */
    private Paint playerPaint;
    private Paint enemyPaint;
    private Paint wallPaint;
    private Paint exitPaint;
    private Paint backgroundPaint;
    private Paint textPaint;
    private Paint projectilePaint;
    private Paint fogPaint;
    
    /**
     * Constructor for programmatic creation.
     */
    public ShooterView(Context context) {
        super(context);
        init();
    }

    /**
     * Constructor for XML inflation.
     */
    public ShooterView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * Constructor for XML inflation with default style.
     */
    public ShooterView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * Initializes the view with paint objects and default settings.
     */
    private void init() {
        // Initialize paint objects
        playerPaint = new Paint();
        playerPaint.setAntiAlias(true);
        playerPaint.setStyle(Paint.Style.FILL);
        playerPaint.setColor(Color.BLUE);
        
        enemyPaint = new Paint();
        enemyPaint.setAntiAlias(true);
        enemyPaint.setStyle(Paint.Style.FILL);
        enemyPaint.setColor(Color.RED);
        
        wallPaint = new Paint();
        wallPaint.setAntiAlias(true);
        wallPaint.setStyle(Paint.Style.STROKE);
        wallPaint.setStrokeWidth(8);
        wallPaint.setColor(Color.GRAY);
        
        exitPaint = new Paint();
        exitPaint.setAntiAlias(true);
        exitPaint.setStyle(Paint.Style.FILL);
        exitPaint.setColor(Color.GREEN);
        
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.WHITE);
        backgroundPaint.setStyle(Paint.Style.FILL);
        
        textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30);
        textPaint.setTextAlign(Paint.Align.CENTER);
        
        projectilePaint = new Paint();
        projectilePaint.setAntiAlias(true);
        projectilePaint.setStyle(Paint.Style.FILL);
        projectilePaint.setColor(Color.YELLOW);
        
        fogPaint = new Paint();
        fogPaint.setAntiAlias(true);
        fogPaint.setStyle(Paint.Style.FILL);
        fogPaint.setColor(Color.rgb(128, 128, 128));
    }

    /**
     * Sets the reference to the game activity.
     */
    public void setGameActivity(ShooterGameActivity activity) {
        this.gameActivity = activity;
    }

    /**
     * Handles touch events for player movement.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameActivity == null) return false;
        
        // Only handle touch events if they're not on UI elements
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                // Check if touch is within the game area (not on buttons)
                if (event.getY() < getHeight() - 200) {
                    // For shooter game, touch moves player towards touch point
                    gameActivity.handlePlayerMove(event.getX(), event.getY());
                    return true;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    /**
     * Draws the shooter game elements.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (gameActivity == null) return;
        
        // Draw background
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Draw walls with visibility control
        drawWalls(canvas);
        
        // Draw enemies
        drawEnemies(canvas);
        
        // Draw projectiles
        drawProjectiles(canvas);
        
        // Draw exit
        drawExit(canvas);
        
        // Draw player
        drawPlayer(canvas);
        
        // Draw fog of war if needed
        drawFogOfWar(canvas);
        
        // Draw instructions
        drawInstructions(canvas);
    }

    /**
     * Draws the maze walls with visibility control.
     */
    private void drawWalls(Canvas canvas) {
        float[][] walls = gameActivity.getWalls();
        
        for (float[] wall : walls) {
            if (shouldDrawElement(wall[0], wall[1], wall[2], wall[3])) {
                canvas.drawLine(wall[0], wall[1], wall[2], wall[3], wallPaint);
            }
        }
    }
    
    /**
     * Draws the enemies.
     */
    private void drawEnemies(Canvas canvas) {
        List<ShooterGameActivity.Enemy> enemies = gameActivity.getEnemies();
        
        for (ShooterGameActivity.Enemy enemy : enemies) {
            if (enemy.alive && shouldDrawElement(enemy.x, enemy.y, enemy.x, enemy.y)) {
                // Draw enemy as triangle
                Path triangle = new Path();
                triangle.moveTo(enemy.x, enemy.y - 15);
                triangle.lineTo(enemy.x - 15, enemy.y + 15);
                triangle.lineTo(enemy.x + 15, enemy.y + 15);
                triangle.close();
                
                // Color based on health
                if (enemy.health > 1) {
                    enemyPaint.setColor(Color.rgb(255, 0, 255)); // Magenta for tough enemies
                } else {
                    enemyPaint.setColor(Color.RED);
                }
                
                canvas.drawPath(triangle, enemyPaint);
                
                // Draw enemy border
                Paint borderPaint = new Paint();
                borderPaint.setAntiAlias(true);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(3);
                borderPaint.setColor(Color.BLACK);
                canvas.drawPath(triangle, borderPaint);
                
                // Draw enemy number
                textPaint.setColor(Color.WHITE);
                textPaint.setTextSize(16);
                canvas.drawText(String.valueOf(enemy.id), enemy.x, enemy.y + 5, textPaint);
            }
        }
    }
    
    /**
     * Draws all projectiles.
     */
    private void drawProjectiles(Canvas canvas) {
        // Draw player projectiles
        List<ShooterGameActivity.Projectile> playerProjectiles = gameActivity.getPlayerProjectiles();
        for (ShooterGameActivity.Projectile proj : playerProjectiles) {
            if (proj.active && shouldDrawElement(proj.x, proj.y, proj.x, proj.y)) {
                projectilePaint.setColor(Color.YELLOW);
                canvas.drawCircle(proj.x, proj.y, 5, projectilePaint);
            }
        }
        
        // Draw enemy projectiles
        List<ShooterGameActivity.Projectile> enemyProjectiles = gameActivity.getEnemyProjectiles();
        for (ShooterGameActivity.Projectile proj : enemyProjectiles) {
            if (proj.active && shouldDrawElement(proj.x, proj.y, proj.x, proj.y)) {
                projectilePaint.setColor(Color.RED);
                canvas.drawCircle(proj.x, proj.y, 5, projectilePaint);
            }
        }
    }
    
    /**
     * Draws the exit point.
     */
    private void drawExit(Canvas canvas) {
        if (gameActivity.getEnemiesKilled() >= gameActivity.getTotalEnemies()) {
            if (shouldDrawElement(gameActivity.getExitX(), gameActivity.getExitY(), 
                                gameActivity.getExitX(), gameActivity.getExitY())) {
                exitPaint.setColor(Color.GREEN);
                canvas.drawCircle(gameActivity.getExitX(), gameActivity.getExitY(), 25, exitPaint);
                
                // Draw door symbol
                textPaint.setColor(Color.DKGRAY);
                textPaint.setTextSize(30);
                canvas.drawText("🚪", gameActivity.getExitX(), gameActivity.getExitY() + 10, textPaint);
            }
        }
    }
    
    /**
     * Draws the player character.
     */
    private void drawPlayer(Canvas canvas) {
        float playerX = gameActivity.getPlayerX();
        float playerY = gameActivity.getPlayerY();
        int playerDirection = gameActivity.getPlayerDirection();
        
        // Draw player as square
        RectF rect = new RectF(playerX - 15, playerY - 15, playerX + 15, playerY + 15);
        playerPaint.setColor(Color.BLUE);
        canvas.drawRect(rect, playerPaint);
        
        // Draw player border
        Paint borderPaint = new Paint();
        borderPaint.setAntiAlias(true);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3);
        borderPaint.setColor(Color.BLACK);
        canvas.drawRect(rect, borderPaint);
        
        // Draw direction indicator
        Paint directionPaint = new Paint();
        directionPaint.setAntiAlias(true);
        directionPaint.setStyle(Paint.Style.FILL);
        directionPaint.setColor(Color.WHITE);
        
        // Draw arrow in shooting direction
        float arrowLength = 20;
        float arrowX = playerX, arrowY = playerY;
        
        switch (playerDirection) {
            case 0: // Up
                arrowY -= arrowLength;
                break;
            case 1: // Right
                arrowX += arrowLength;
                break;
            case 2: // Down
                arrowY += arrowLength;
                break;
            case 3: // Left
                arrowX -= arrowLength;
                break;
        }
        
        canvas.drawCircle(arrowX, arrowY, 5, directionPaint);
    }
    
    /**
     * Determines if an element should be drawn based on visibility settings.
     */
    private boolean shouldDrawElement(float x1, float y1, float x2, float y2) {
        if (gameActivity.isMapFullyVisible()) {
            return true;
        }
        
        if (gameActivity.isMapHidden()) {
            float playerX = gameActivity.getPlayerX();
            float playerY = gameActivity.getPlayerY();
            float visibilityRadius = gameActivity.getVisibilityRadius();
            
            float dist1 = (float) Math.sqrt(Math.pow(x1 - playerX, 2) + Math.pow(y1 - playerY, 2));
            float dist2 = (float) Math.sqrt(Math.pow(x2 - playerX, 2) + Math.pow(y2 - playerY, 2));
            
            return dist1 <= visibilityRadius || dist2 <= visibilityRadius;
        } else {
            return true;
        }
    }
    
    /**
     * Draws fog of war overlay.
     */
    private void drawFogOfWar(Canvas canvas) {
        if (gameActivity.isMapHidden()) {
            float playerX = gameActivity.getPlayerX();
            float playerY = gameActivity.getPlayerY();
            float visibilityRadius = gameActivity.getVisibilityRadius();
            
            for (int x = 0; x < getWidth(); x += 20) {
                for (int y = 0; y < getHeight(); y += 20) {
                    float distance = (float) Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));
                    
                    if (distance > visibilityRadius) {
                        float opacity = Math.min(1.0f, (distance - visibilityRadius) / 100.0f);
                        fogPaint.setAlpha((int)(opacity * 128));
                        canvas.drawCircle(x, y, 10, fogPaint);
                    }
                }
            }
        } else if (!gameActivity.isMapFullyVisible()) {
            for (int x = 0; x < getWidth(); x += 40) {
                for (int y = 0; y < getHeight(); y += 40) {
                    if (Math.random() < 0.3) {
                        fogPaint.setAlpha(64);
                        canvas.drawCircle(x, y, 20, fogPaint);
                    }
                }
            }
        }
    }

    /**
     * Draws game instructions and status.
     */
    private void drawInstructions(Canvas canvas) {
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(20);
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        String instruction;
        
        if (gameActivity.isGameCompleted()) {
            instruction = "🎉 Level Completed! Tap 'New Game' to continue!";
        } else if (gameActivity.isGameFailed()) {
            instruction = "💀 Game Over! Tap 'New Game' to restart!";
        } else {
            int killed = gameActivity.getEnemiesKilled();
            int total = gameActivity.getTotalEnemies();
            instruction = "Eliminate enemies: " + killed + "/" + total + " | Lives: " + gameActivity.getPlayerLives();
        }
        
        canvas.drawText(instruction, 20, 40, textPaint);
        
        // Draw start position indicator
        textPaint.setColor(Color.GRAY);
        canvas.drawText("START", 50, 80, textPaint);
        
        // Draw visibility status
        if (!gameActivity.isMapFullyVisible()) {
            textPaint.setColor(Color.rgb(128, 128, 128));
            if (gameActivity.isMapHidden()) {
                canvas.drawText("Fog of War: ON", 20, 120, textPaint);
            } else {
                canvas.drawText("Partial Visibility", 20, 120, textPaint);
            }
        }
    }
} 