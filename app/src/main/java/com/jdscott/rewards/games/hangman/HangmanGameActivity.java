package com.jdscott.rewards.games.hangman;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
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
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Hangman Game Activity for Children's Rewards App
 * 
 * This activity provides a classic hangman game with hard word list,
 * alphabet display, and progressive hangman drawing.
 * 
 * Features include:
 * - Hard word list for challenging gameplay
 * - Alphabet buttons for letter selection
 * - Progressive hangman drawing (6 wrong guesses)
 * - Word display with underscores and revealed letters
 * - Point system (1 point per 5 correct hangmen)
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class HangmanGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for word selection */
    private Random random;
    
    // UI Components
    private HangmanView hangmanView;
    private TextView wordTextView;
    private TextView statusTextView;
    private TextView scoreTextView;
    private TextView statsTextView;
    private Button newGameButton;
    private Button[] letterButtons;
    
    // Game State
    private int currentLevel = 1;
    private int completedGames = 0;
    private int totalAttempts = 0;
    private int correctHangmen = 0;
    private boolean gameCompleted = false;
    private boolean gameFailed = false;
    
    // Word and guessing state
    private String currentWord = "";
    private String displayWord = "";
    private List<Character> guessedLetters;
    private int wrongGuesses = 0;
    private final int MAX_WRONG_GUESSES = 6;
    
    // Hard word list
    private static final String[] HARD_WORDS = {
        "ABSOLUTE", "ADVANTAGE", "BEAUTIFUL", "CHALLENGE", "DIFFICULT",
        "EXCELLENT", "FANTASTIC", "GENEROUS", "HAPPINESS", "IMPORTANT",
        "JOURNEY", "KNOWLEDGE", "LANGUAGE", "MAGNIFICENT", "NATURAL",
        "OPPORTUNITY", "PERFECT", "QUALITY", "REMARKABLE", "SURPRISE",
        "TREASURE", "UNDERSTAND", "VALUABLE", "WONDERFUL", "EXCITING",
        "BRILLIANT", "CREATIVE", "DETERMINED", "ENERGETIC", "FRIENDLY",
        "GRATEFUL", "HONEST", "INSPIRING", "JOYFUL", "KINDNESS",
        "LEADERSHIP", "MOTIVATION", "NURTURING", "OPTIMISTIC", "PASSIONATE",
        "RESPECTFUL", "SUCCESSFUL", "THOUGHTFUL", "UNIQUE", "VICTORIOUS",
        "WISDOM", "EXPERIENCE", "BALANCE", "COURAGE", "DEDICATION"
    };
    
    /**
     * Called when the activity is first created.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hangman_game);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();
        guessedLetters = new ArrayList<>();

        initializeViews();
        setupButtons();
        startNewGame();
        updateDisplay();
    }
    
    /**
     * Initializes all UI components.
     */
    private void initializeViews() {
        hangmanView = findViewById(R.id.hangman_view);
        wordTextView = findViewById(R.id.tv_word);
        statusTextView = findViewById(R.id.tv_status);
        scoreTextView = findViewById(R.id.tv_score);
        statsTextView = findViewById(R.id.tv_stats);
        newGameButton = findViewById(R.id.btn_new_game);
        
        // Initialize letter buttons array
        letterButtons = new Button[26];
        for (int i = 0; i < 26; i++) {
            int buttonId = getResources().getIdentifier("btn_" + (char)('a' + i), "id", getPackageName());
            letterButtons[i] = findViewById(buttonId);
        }
        
        // Set up hangman view
        hangmanView.setGameActivity(this);
    }
    
    /**
     * Sets up click listeners for all buttons.
     */
    private void setupButtons() {
        newGameButton.setOnClickListener(v -> startNewGame());
        
        // Set up letter buttons
        for (int i = 0; i < 26; i++) {
            final int letterIndex = i;
            final char letter = (char)('a' + i);
            
            if (letterButtons[i] != null) {
                letterButtons[i].setOnClickListener(v -> guessLetter(letter));
            }
        }
    }
    
    /**
     * Starts a new hangman game.
     */
    private void startNewGame() {
        // Reset game state
        gameCompleted = false;
        gameFailed = false;
        wrongGuesses = 0;
        guessedLetters.clear();
        
        // Select a random word
        currentWord = HARD_WORDS[random.nextInt(HARD_WORDS.length)];
        
        // Create display word with underscores
        StringBuilder display = new StringBuilder();
        for (int i = 0; i < currentWord.length(); i++) {
            display.append("_ ");
        }
        displayWord = display.toString().trim();
        
        // Reset letter buttons
        resetLetterButtons();
        
        // Update display
        updateDisplay();
        hangmanView.invalidate();
        
        Toast.makeText(this, "New game started! Guess the word", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Handles letter guessing.
     */
    private void guessLetter(char letter) {
        if (gameCompleted || gameFailed) return;
        
        char upperLetter = Character.toUpperCase(letter);
        
        // Check if letter was already guessed
        if (guessedLetters.contains(upperLetter)) {
            Toast.makeText(this, "Letter already guessed!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Add to guessed letters
        guessedLetters.add(upperLetter);
        
        // Check if letter is in the word
        boolean letterFound = false;
        StringBuilder newDisplay = new StringBuilder();
        
        for (int i = 0; i < currentWord.length(); i++) {
            if (currentWord.charAt(i) == upperLetter) {
                newDisplay.append(upperLetter).append(" ");
                letterFound = true;
            } else {
                // Keep existing letter or underscore
                int displayIndex = i * 2;
                if (displayIndex < displayWord.length()) {
                    newDisplay.append(displayWord.charAt(displayIndex)).append(" ");
                } else {
                    newDisplay.append("_ ");
                }
            }
        }
        
        displayWord = newDisplay.toString().trim();
        
        // Update button state
        updateLetterButton(letter, letterFound);
        
        if (letterFound) {
            Toast.makeText(this, "Correct! Letter '" + letter + "' found", Toast.LENGTH_SHORT).show();
            
            // Check if word is complete
            if (!displayWord.contains("_")) {
                gameCompleted = true;
                completedGames++;
                correctHangmen++;
                totalAttempts++;
                
                // Award points every 5 correct hangmen
                if (correctHangmen % 5 == 0) {
                    awardPoints();
                    Toast.makeText(this, "🎉 5 correct hangmen! +1 point", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "🎉 Word completed! Great job!", Toast.LENGTH_LONG).show();
                }
            }
        } else {
            wrongGuesses++;
            Toast.makeText(this, "Wrong! Letter '" + letter + "' not in word", Toast.LENGTH_SHORT).show();
            
            if (wrongGuesses >= MAX_WRONG_GUESSES) {
                gameFailed = true;
                totalAttempts++;
                Toast.makeText(this, "💀 Game Over! Word was: " + currentWord, Toast.LENGTH_LONG).show();
            }
        }
        
        updateDisplay();
        hangmanView.invalidate();
    }
    
    /**
     * Updates the state of a letter button.
     */
    private void updateLetterButton(char letter, boolean correct) {
        int index = Character.toLowerCase(letter) - 'a';
        if (index >= 0 && index < 26 && letterButtons[index] != null) {
            Button button = letterButtons[index];
            button.setEnabled(false);
            
            if (correct) {
                button.setBackgroundColor(Color.GREEN);
                button.setTextColor(Color.WHITE);
            } else {
                button.setBackgroundColor(Color.RED);
                button.setTextColor(Color.WHITE);
            }
        }
    }
    
    /**
     * Resets all letter buttons to initial state.
     */
    private void resetLetterButtons() {
        for (int i = 0; i < 26; i++) {
            if (letterButtons[i] != null) {
                letterButtons[i].setEnabled(true);
                letterButtons[i].setBackgroundResource(R.drawable.button_background);
                letterButtons[i].setTextColor(Color.WHITE);
            }
        }
    }
    
    /**
     * Awards points to the current user.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_HANGMAN, "Hangman Game", 1, 1, 
                "Hangman game - 5 correct hangmen completed");
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_HANGMAN, "Hangman Game", 1, 1);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
        }
    }
    
    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        scoreTextView.setText("Completed: " + completedGames);
        statsTextView.setText("Attempts: " + totalAttempts + " | Success Rate: " + 
            (totalAttempts > 0 ? (completedGames * 100 / totalAttempts) : 0) + "%");
        
        // Update word display
        wordTextView.setText(displayWord);
        
        // Update status
        if (gameCompleted) {
            statusTextView.setText("🎉 Word completed! Tap 'New Game' to continue!");
        } else if (gameFailed) {
            statusTextView.setText("💀 Game Over! Word was: " + currentWord);
        } else {
            statusTextView.setText("Wrong guesses: " + wrongGuesses + "/" + MAX_WRONG_GUESSES + 
                " | Correct hangmen: " + correctHangmen);
        }
    }
    
    // Getter methods for HangmanView
    public String getCurrentWord() { return currentWord; }
    public String getDisplayWord() { return displayWord; }
    public List<Character> getGuessedLetters() { return guessedLetters; }
    public int getWrongGuesses() { return wrongGuesses; }
    public int getMaxWrongGuesses() { return MAX_WRONG_GUESSES; }
    public boolean isGameCompleted() { return gameCompleted; }
    public boolean isGameFailed() { return gameFailed; }
    public int getCorrectHangmen() { return correctHangmen; }
    
    /**
     * Called when the activity is being destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        rewardsEngine.shutdown();
    }
} 