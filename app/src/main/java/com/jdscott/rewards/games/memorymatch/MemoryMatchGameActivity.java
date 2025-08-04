package com.jdscott.rewards.games.memorymatch;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.rewards.RewardsEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Memory Match Game Activity for Children's Rewards App
 * 
 * This activity provides a card matching game where players flip cards
 * to find matching pairs. The game tracks score, moves, and matches
 * to award points based on performance.
 * 
 * Features include:
 * - 4x4 grid of cards with emoji symbols
 * - Card flipping animation and matching logic
 * - Score tracking and move counting
 * - Points awarded for every 5 matches
 * - Simple and engaging gameplay for children
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class MemoryMatchGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    // UI Components
    private GridLayout gameGrid;
    private TextView scoreTextView;
    private TextView matchesTextView;
    private TextView movesTextView;
    private Button newGameButton;
    private Button backButton;
    
    // Game State
    private List<Card> cards;
    private Card firstCard;
    private Card secondCard;
    private boolean canFlip = true;
    private int score = 0;
    private int matches = 0;
    private int moves = 0;
    private int correctMatches = 0;
    
    // Game Configuration
    private static final int GRID_SIZE = 4;
    private static final int TOTAL_CARDS = GRID_SIZE * GRID_SIZE;
    private static final int PAIRS_COUNT = TOTAL_CARDS / 2;
    
    // Emoji symbols for cards
    private static final String[] EMOJIS = {
        "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
        "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔"
    };
    
    /**
     * Card class to represent individual cards in the game
     */
    public static class Card {
        public String symbol;
        public boolean isFlipped = false;
        public boolean isMatched = false;
        public Button button;
        public int position;
        
        public Card(String symbol, int position) {
            this.symbol = symbol;
            this.position = position;
        }
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory_match_game);
        
        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        
        // Initialize UI
        initializeViews();
        setupButtons();
        
        // Start new game
        startNewGame();
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeViews() {
        gameGrid = findViewById(R.id.game_grid);
        scoreTextView = findViewById(R.id.tv_score);
        matchesTextView = findViewById(R.id.tv_matches);
        movesTextView = findViewById(R.id.tv_moves);
        newGameButton = findViewById(R.id.btn_new_game);
        backButton = findViewById(R.id.btn_back);
    }
    
    /**
     * Sets up button click listeners
     */
    private void setupButtons() {
        newGameButton.setOnClickListener(v -> startNewGame());
        backButton.setOnClickListener(v -> finish());
    }
    
    /**
     * Starts a new game
     */
    private void startNewGame() {
        // Reset game state
        score = 0;
        matches = 0;
        moves = 0;
        correctMatches = 0;
        firstCard = null;
        secondCard = null;
        canFlip = true;
        
        // Clear grid
        gameGrid.removeAllViews();
        
        // Create and shuffle cards
        createCards();
        shuffleCards();
        
        // Create card buttons
        createCardButtons();
        
        // Update display
        updateDisplay();
    }
    
    /**
     * Creates the card pairs
     */
    private void createCards() {
        cards = new ArrayList<>();
        
        // Create pairs of cards
        for (int i = 0; i < PAIRS_COUNT; i++) {
            String emoji = EMOJIS[i];
            cards.add(new Card(emoji, i * 2));
            cards.add(new Card(emoji, i * 2 + 1));
        }
    }
    
    /**
     * Shuffles the cards randomly
     */
    private void shuffleCards() {
        Collections.shuffle(cards);
    }
    
    /**
     * Creates the card buttons in the grid
     */
    private void createCardButtons() {
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            
            Button cardButton = new Button(this);
            cardButton.setText("❓");
            cardButton.setTextSize(24);
            cardButton.setBackgroundColor(Color.LTGRAY);
            cardButton.setTextColor(Color.BLACK);
            
            // Set button size
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(4, 4, 4, 4);
            cardButton.setLayoutParams(params);
            
            // Set click listener
            final int cardIndex = i;
            cardButton.setOnClickListener(v -> flipCard(cardIndex));
            
            card.button = cardButton;
            gameGrid.addView(cardButton);
        }
    }
    
    /**
     * Handles card flipping
     */
    private void flipCard(int cardIndex) {
        if (!canFlip) return;
        
        Card card = cards.get(cardIndex);
        if (card.isFlipped || card.isMatched) return;
        
        // Flip the card
        card.isFlipped = true;
        card.button.setText(card.symbol);
        card.button.setBackgroundColor(Color.WHITE);
        
        // Check if this is the first or second card
        if (firstCard == null) {
            firstCard = card;
        } else {
            secondCard = card;
            moves++;
            checkMatch();
        }
        
        updateDisplay();
    }
    
    /**
     * Checks if the two flipped cards match
     */
    private void checkMatch() {
        canFlip = false;
        
        if (firstCard.symbol.equals(secondCard.symbol)) {
            // Match found
            firstCard.isMatched = true;
            secondCard.isMatched = true;
            matches++;
            correctMatches++;
            score += 10;
            
            // Check if game is complete
            if (matches == PAIRS_COUNT) {
                gameComplete();
            }
            
            // Award points every 5 matches
            if (correctMatches % 5 == 0) {
                awardPoints();
            }
            
            // Reset for next turn
            firstCard = null;
            secondCard = null;
            canFlip = true;
        } else {
            // No match, flip cards back after delay
            new Handler().postDelayed(() -> {
                firstCard.isFlipped = false;
                secondCard.isFlipped = false;
                firstCard.button.setText("❓");
                secondCard.button.setText("❓");
                firstCard.button.setBackgroundColor(Color.LTGRAY);
                secondCard.button.setBackgroundColor(Color.LTGRAY);
                
                firstCard = null;
                secondCard = null;
                canFlip = true;
            }, 1000);
        }
    }
    
    /**
     * Handles game completion
     */
    private void gameComplete() {
        new AlertDialog.Builder(this)
            .setTitle("🎉 Game Complete!")
            .setMessage("Congratulations! You found all the matches!\n\n" +
                       "Score: " + score + "\n" +
                       "Moves: " + moves + "\n" +
                       "Matches: " + matches)
            .setPositiveButton("Play Again", (dialog, which) -> startNewGame())
            .setNegativeButton("Back to Menu", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
    
    /**
     * Awards points for completing matches
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_MEMORY_MATCH, 
                "Memory Match - " + correctMatches + " matches", 
                Constants.MEMORY_MATCH_POINTS_PER_5_MATCHES, 1,
                "Memory Match Game - " + correctMatches + " matches completed");
            
            Toast.makeText(this, "🎯 +" + Constants.MEMORY_MATCH_POINTS_PER_5_MATCHES + 
                         " points for " + correctMatches + " matches!", 
                         Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Updates the display with current game information
     */
    private void updateDisplay() {
        scoreTextView.setText("Score: " + score);
        matchesTextView.setText("Matches: " + matches);
        movesTextView.setText("Moves: " + moves);
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Save game state if needed
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Restore game state if needed
    }
} 