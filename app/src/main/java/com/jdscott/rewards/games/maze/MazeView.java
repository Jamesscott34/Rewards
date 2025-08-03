package com.jdscott.rewards.games.maze;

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
 * Custom View for rendering the maze game.
 * Handles drawing of player, walls, targets, objectives, and touch input.
 * 
 * @author Development Team
 * @version 2.0.0
 * @since 2024
 */
public class MazeView extends View {
    
    /** Reference to the game activity for accessing game state */
    private MazeGameActivity gameActivity;
    
    /** Paint objects for different drawing elements */
    private Paint playerPaint;
    private Paint wallPaint;
    private Paint targetPaint;
    private Paint exitPaint;
    private Paint backgroundPaint;
    private Paint textPaint;
    private Paint objectivePaint;
    private Paint fogPaint;
    
    /**
     * Constructor for programmatic creation.
     * 
     * @param context The context in which the view is running
     */
    public MazeView(Context context) {
        super(context);
        init();
    }

    /**
     * Constructor for XML inflation.
     * 
     * @param context The context in which the view is running
     * @param attrs The attributes of the XML tag that is inflating the view
     */
    public MazeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * Constructor for XML inflation with default style.
     * 
     * @param context The context in which the view is running
     * @param attrs The attributes of the XML tag that is inflating the view
     * @param defStyleAttr An attribute in the current theme that contains a reference to a style resource
     */
    public MazeView(Context context, AttributeSet attrs, int defStyleAttr) {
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
        
        wallPaint = new Paint();
        wallPaint.setAntiAlias(true);
        wallPaint.setStyle(Paint.Style.STROKE);
        wallPaint.setStrokeWidth(8);
        wallPaint.setColor(Color.GRAY);
        
        targetPaint = new Paint();
        targetPaint.setAntiAlias(true);
        targetPaint.setStyle(Paint.Style.FILL);
        targetPaint.setColor(Color.YELLOW);
        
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
        
        objectivePaint = new Paint();
        objectivePaint.setAntiAlias(true);
        objectivePaint.setStyle(Paint.Style.FILL);
        objectivePaint.setColor(Color.rgb(255, 215, 0)); // Gold color
        
        fogPaint = new Paint();
        fogPaint.setAntiAlias(true);
        fogPaint.setStyle(Paint.Style.FILL);
        fogPaint.setColor(Color.rgb(128, 128, 128)); // Gray fog
    }

    /**
     * Sets the reference to the game activity.
     * 
     * @param activity The maze game activity
     */
    public void setGameActivity(MazeGameActivity activity) {
        this.gameActivity = activity;
    }

    /**
     * Handles touch events for player movement.
     * 
     * @param event The motion event
     * @return true if the event was handled, false otherwise
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameActivity == null) return false;
        
        // Only handle touch events if they're not on UI elements
        // This prevents interference with buttons
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                // Check if touch is within the maze area (not on buttons)
                if (event.getY() < getHeight() - 200) { // Leave space for buttons
                    gameActivity.handlePlayerMove(event.getX(), event.getY());
                    return true;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    /**
     * Draws the maze game elements.
     * 
     * @param canvas The canvas on which to draw
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (gameActivity == null) return;
        
        // Draw background
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Draw walls with visibility control
        drawWalls(canvas);
        
        // Draw objectives
        drawObjectives(canvas);
        
        // Draw targets
        drawTargets(canvas);
        
        // Draw player
        drawPlayer(canvas);
        
        // Draw fog of war if needed
        drawFogOfWar(canvas);
        
        // Draw instructions
        drawInstructions(canvas);
    }

    /**
     * Draws the maze walls with visibility control.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawWalls(Canvas canvas) {
        float[][] walls = gameActivity.getWalls();
        float playerX = gameActivity.getPlayerX();
        float playerY = gameActivity.getPlayerY();
        
        for (float[] wall : walls) {
            // Check visibility based on game state
            if (shouldDrawElement(wall[0], wall[1], wall[2], wall[3])) {
                canvas.drawLine(wall[0], wall[1], wall[2], wall[3], wallPaint);
            }
        }
    }
    
    /**
     * Draws the objectives that the player must collect.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawObjectives(Canvas canvas) {
        List<MazeGameActivity.Objective> objectives = gameActivity.getObjectives();
        
        for (MazeGameActivity.Objective obj : objectives) {
            if (!obj.collected && shouldDrawElement(obj.x, obj.y, obj.x, obj.y)) {
                // Draw objective circle
                canvas.drawCircle(obj.x, obj.y, 25, objectivePaint);
                
                // Draw objective number
                textPaint.setColor(Color.BLACK);
                textPaint.setTextSize(20);
                canvas.drawText(String.valueOf(obj.id), obj.x, obj.y + 8, textPaint);
                
                // Draw star symbol
                textPaint.setColor(Color.rgb(255, 165, 0)); // Orange color
                textPaint.setTextSize(30);
                canvas.drawText("⭐", obj.x, obj.y + 15, textPaint);
            }
        }
    }

    /**
     * Draws the target and exit points.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawTargets(Canvas canvas) {
        int gameStage = gameActivity.getGameStage();
        
        // Draw center target (⭐) - only show if all objectives are collected
        if (gameStage == 0 && gameActivity.getObjectivesCollected() >= gameActivity.getTotalObjectives()) {
            if (shouldDrawElement(gameActivity.getTargetX(), gameActivity.getTargetY(), 
                                gameActivity.getTargetX(), gameActivity.getTargetY())) {
                targetPaint.setColor(Color.YELLOW);
                canvas.drawCircle(gameActivity.getTargetX(), gameActivity.getTargetY(), 25, targetPaint);
                
                // Draw star symbol
                textPaint.setColor(Color.rgb(255, 165, 0)); // Orange color
                canvas.drawText("⭐", gameActivity.getTargetX(), gameActivity.getTargetY() + 10, textPaint);
            }
        }
        
        // Draw exit (🚪)
        if (gameStage >= 1) {
            if (shouldDrawElement(gameActivity.getExitX(), gameActivity.getExitY(), 
                                gameActivity.getExitX(), gameActivity.getExitY())) {
                exitPaint.setColor(Color.GREEN);
                canvas.drawCircle(gameActivity.getExitX(), gameActivity.getExitY(), 25, exitPaint);
                
                // Draw door symbol
                textPaint.setColor(Color.DKGRAY);
                canvas.drawText("🚪", gameActivity.getExitX(), gameActivity.getExitY() + 10, textPaint);
            }
        }
    }
    
    /**
     * Determines if an element should be drawn based on visibility settings.
     * 
     * @param x1 First X coordinate
     * @param y1 First Y coordinate
     * @param x2 Second X coordinate
     * @param y2 Second Y coordinate
     * @return true if element should be drawn, false otherwise
     */
    private boolean shouldDrawElement(float x1, float y1, float x2, float y2) {
        if (gameActivity.isMapFullyVisible()) {
            return true; // Everything visible
        }
        
        if (gameActivity.isMapHidden()) {
            // Only show elements within visibility radius of player
            float playerX = gameActivity.getPlayerX();
            float playerY = gameActivity.getPlayerY();
            float visibilityRadius = gameActivity.getVisibilityRadius();
            
            // Check if any point of the element is within visibility radius
            float dist1 = (float) Math.sqrt(Math.pow(x1 - playerX, 2) + Math.pow(y1 - playerY, 2));
            float dist2 = (float) Math.sqrt(Math.pow(x2 - playerX, 2) + Math.pow(y2 - playerY, 2));
            
            return dist1 <= visibilityRadius || dist2 <= visibilityRadius;
        } else {
            // Partial visibility - show most elements but with some fog
            return true;
        }
    }
    
    /**
     * Draws fog of war overlay.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawFogOfWar(Canvas canvas) {
        if (gameActivity.isMapHidden()) {
            // Draw fog everywhere except around player
            float playerX = gameActivity.getPlayerX();
            float playerY = gameActivity.getPlayerY();
            float visibilityRadius = gameActivity.getVisibilityRadius();
            
            // Create a radial gradient effect around the player
            for (int x = 0; x < getWidth(); x += 20) {
                for (int y = 0; y < getHeight(); y += 20) {
                    float distance = (float) Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));
                    
                    if (distance > visibilityRadius) {
                        // Calculate fog opacity based on distance
                        float opacity = Math.min(1.0f, (distance - visibilityRadius) / 100.0f);
                        fogPaint.setAlpha((int)(opacity * 128)); // Max alpha 128 for semi-transparent
                        canvas.drawCircle(x, y, 10, fogPaint);
                    }
                }
            }
        } else if (!gameActivity.isMapFullyVisible()) {
            // Draw partial fog - cover some areas randomly
            for (int x = 0; x < getWidth(); x += 40) {
                for (int y = 0; y < getHeight(); y += 40) {
                    if (Math.random() < 0.3) { // 30% chance of fog in each area
                        fogPaint.setAlpha(64); // Light fog
                        canvas.drawCircle(x, y, 20, fogPaint);
                    }
                }
            }
        }
    }

    /**
     * Draws the player character based on selection.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawPlayer(Canvas canvas) {
        String playerType = gameActivity.getCurrentPlayer();
        float playerX = gameActivity.getPlayerX();
        float playerY = gameActivity.getPlayerY();
        
        // Set player color based on type
        switch (playerType) {
            case "Square":
                playerPaint.setColor(Color.BLUE);
                // Draw square
                RectF rect = new RectF(playerX - 15, playerY - 15, playerX + 15, playerY + 15);
                canvas.drawRect(rect, playerPaint);
                break;
                
            case "Circle":
                playerPaint.setColor(Color.RED);
                // Draw circle
                canvas.drawCircle(playerX, playerY, 15, playerPaint);
                break;
                
            case "Triangle":
                playerPaint.setColor(Color.MAGENTA);
                // Draw triangle
                Path triangle = new Path();
                triangle.moveTo(playerX, playerY - 15);
                triangle.lineTo(playerX - 15, playerY + 15);
                triangle.lineTo(playerX + 15, playerY + 15);
                triangle.close();
                canvas.drawPath(triangle, playerPaint);
                break;
        }
        
        // Draw player border
        Paint borderPaint = new Paint();
        borderPaint.setAntiAlias(true);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3);
        borderPaint.setColor(Color.BLACK);
        
        switch (playerType) {
            case "Square":
                RectF rectBorder = new RectF(playerX - 15, playerY - 15, playerX + 15, playerY + 15);
                canvas.drawRect(rectBorder, borderPaint);
                break;
                
            case "Circle":
                canvas.drawCircle(playerX, playerY, 15, borderPaint);
                break;
                
            case "Triangle":
                Path triangleBorder = new Path();
                triangleBorder.moveTo(playerX, playerY - 15);
                triangleBorder.lineTo(playerX - 15, playerY + 15);
                triangleBorder.lineTo(playerX + 15, playerY + 15);
                triangleBorder.close();
                canvas.drawPath(triangleBorder, borderPaint);
                break;
        }
    }

    /**
     * Draws game instructions and status.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawInstructions(Canvas canvas) {
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(20);
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        int gameStage = gameActivity.getGameStage();
        String instruction;
        
        if (gameActivity.isMazeCompleted()) {
            instruction = "🎉 Maze Completed! Tap 'New Maze' to continue!";
        } else if (gameStage == 0) {
            int collected = gameActivity.getObjectivesCollected();
            int total = gameActivity.getTotalObjectives();
            instruction = "Collect objectives: " + collected + "/" + total + " (⭐)";
        } else {
            instruction = "Navigate to the exit (🚪) to complete the maze";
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