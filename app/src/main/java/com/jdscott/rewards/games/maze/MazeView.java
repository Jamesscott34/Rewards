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

/**
 * Custom View for rendering the maze game.
 * Handles drawing of player, walls, targets, and touch input.
 * 
 * @author Development Team
 * @version 1.0.0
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
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                gameActivity.handlePlayerMove(event.getX(), event.getY());
                return true;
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
        
        // Draw walls
        drawWalls(canvas);
        
        // Draw targets
        drawTargets(canvas);
        
        // Draw player
        drawPlayer(canvas);
        
        // Draw instructions
        drawInstructions(canvas);
    }

    /**
     * Draws the maze walls.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawWalls(Canvas canvas) {
        float[][] walls = gameActivity.getWalls();
        for (float[] wall : walls) {
            canvas.drawLine(wall[0], wall[1], wall[2], wall[3], wallPaint);
        }
    }

    /**
     * Draws the target and exit points.
     * 
     * @param canvas The canvas to draw on
     */
    private void drawTargets(Canvas canvas) {
        int gameStage = gameActivity.getGameStage();
        
        // Draw center target (⭐)
        if (gameStage == 0) {
            targetPaint.setColor(Color.YELLOW);
            canvas.drawCircle(gameActivity.getTargetX(), gameActivity.getTargetY(), 25, targetPaint);
            
            // Draw star symbol
            textPaint.setColor(Color.rgb(255, 165, 0)); // Orange color
            canvas.drawText("⭐", gameActivity.getTargetX(), gameActivity.getTargetY() + 10, textPaint);
        }
        
        // Draw exit (🚪)
        if (gameStage >= 1) {
            exitPaint.setColor(Color.GREEN);
            canvas.drawCircle(gameActivity.getExitX(), gameActivity.getExitY(), 25, exitPaint);
            
            // Draw door symbol
            textPaint.setColor(Color.DKGRAY);
            canvas.drawText("🚪", gameActivity.getExitX(), gameActivity.getExitY() + 10, textPaint);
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
            instruction = "Navigate to the center (⭐) to continue";
        } else {
            instruction = "Navigate to the exit (🚪) to complete the maze";
        }
        
        canvas.drawText(instruction, 20, 40, textPaint);
        
        // Draw start position indicator
        textPaint.setColor(Color.GRAY);
        canvas.drawText("START", 50, 80, textPaint);
    }
} 