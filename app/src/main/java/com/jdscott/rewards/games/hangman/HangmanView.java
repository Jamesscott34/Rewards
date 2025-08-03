package com.jdscott.rewards.games.hangman;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Custom View for rendering the hangman game.
 * Handles drawing of the progressive hangman figure.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class HangmanView extends View {
    
    /** Reference to the game activity for accessing game state */
    private HangmanGameActivity gameActivity;
    
    /** Paint objects for different drawing elements */
    private Paint hangmanPaint;
    private Paint backgroundPaint;
    private Paint textPaint;
    
    /**
     * Constructor for programmatic creation.
     */
    public HangmanView(Context context) {
        super(context);
        init();
    }

    /**
     * Constructor for XML inflation.
     */
    public HangmanView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * Constructor for XML inflation with default style.
     */
    public HangmanView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * Initializes the view with paint objects and default settings.
     */
    private void init() {
        // Initialize paint objects
        hangmanPaint = new Paint();
        hangmanPaint.setAntiAlias(true);
        hangmanPaint.setStyle(Paint.Style.STROKE);
        hangmanPaint.setStrokeWidth(8);
        hangmanPaint.setColor(Color.BLACK);
        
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
     */
    public void setGameActivity(HangmanGameActivity activity) {
        this.gameActivity = activity;
    }

    /**
     * Draws the hangman game elements.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (gameActivity == null) return;
        
        // Draw background
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Draw hangman
        drawHangman(canvas);
        
        // Draw instructions
        drawInstructions(canvas);
    }

    /**
     * Draws the progressive hangman figure.
     */
    private void drawHangman(Canvas canvas) {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int wrongGuesses = gameActivity.getWrongGuesses();
        
        // Base platform (always drawn)
        canvas.drawLine(centerX - 100, centerY + 100, centerX + 100, centerY + 100, hangmanPaint);
        
        // Vertical pole (always drawn)
        canvas.drawLine(centerX, centerY + 100, centerX, centerY - 100, hangmanPaint);
        
        // Top horizontal bar (always drawn)
        canvas.drawLine(centerX, centerY - 100, centerX + 80, centerY - 100, hangmanPaint);
        
        // Rope (always drawn)
        canvas.drawLine(centerX + 80, centerY - 100, centerX + 80, centerY - 60, hangmanPaint);
        
        // Progressive drawing based on wrong guesses
        if (wrongGuesses >= 1) {
            // Head
            canvas.drawCircle(centerX + 80, centerY - 40, 20, hangmanPaint);
        }
        
        if (wrongGuesses >= 2) {
            // Body
            canvas.drawLine(centerX + 80, centerY - 20, centerX + 80, centerY + 20, hangmanPaint);
        }
        
        if (wrongGuesses >= 3) {
            // Left arm
            canvas.drawLine(centerX + 80, centerY - 10, centerX + 60, centerY + 10, hangmanPaint);
        }
        
        if (wrongGuesses >= 4) {
            // Right arm
            canvas.drawLine(centerX + 80, centerY - 10, centerX + 100, centerY + 10, hangmanPaint);
        }
        
        if (wrongGuesses >= 5) {
            // Left leg
            canvas.drawLine(centerX + 80, centerY + 20, centerX + 60, centerY + 60, hangmanPaint);
        }
        
        if (wrongGuesses >= 6) {
            // Right leg
            canvas.drawLine(centerX + 80, centerY + 20, centerX + 100, centerY + 60, hangmanPaint);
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
            instruction = "🎉 Word completed! Great job!";
        } else if (gameActivity.isGameFailed()) {
            instruction = "💀 Game Over! Try again!";
        } else {
            int wrongGuesses = gameActivity.getWrongGuesses();
            int maxWrong = gameActivity.getMaxWrongGuesses();
            instruction = "Wrong guesses: " + wrongGuesses + "/" + maxWrong;
        }
        
        canvas.drawText(instruction, 20, 40, textPaint);
        
        // Draw correct hangmen count
        int correctHangmen = gameActivity.getCorrectHangmen();
        canvas.drawText("Correct hangmen: " + correctHangmen, 20, 70, textPaint);
        
        // Draw progress to next point
        int progressToNext = 5 - (correctHangmen % 5);
        if (progressToNext < 5) {
            canvas.drawText("Next point in: " + progressToNext + " more correct", 20, 100, textPaint);
        }
    }
} 