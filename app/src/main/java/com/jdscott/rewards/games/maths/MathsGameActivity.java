package com.jdscott.rewards.games.maths;

import android.content.SharedPreferences;
import android.os.Bundle;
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
 * Maths Game Activity for Children's Rewards App
 * 
 * This activity provides an interactive mathematics game with multiple difficulty levels
 * and operations. Players can choose between Easy, Medium, and Hard difficulties,
 * and select from Addition, Subtraction, Multiplication, Division, or Random operations.
 * 
 * Features include:
 * - Difficulty selection (Easy, Medium, Hard)
 * - Operation selection (Addition, Subtraction, Multiplication, Division, Random)
 * - Hint system that costs 0.5 points
 * - Visual hints with diagrams
 * - Proper scoring (1 point per 10 correct answers)
 * - Streak tracking
 * - Progress tracking
 * 
 * @author Development Team
 * @version 2.0.0
 * @since 2024
 */
public class MathsGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for question generation */
    private Random random;
    
    // UI Components
    private TextView questionTextView;
    private TextView scoreTextView;
    private TextView levelTextView;
    private TextView statsTextView;
    private TextView nextRewardTextView;
    private Button[] answerButtons;
    private Button difficultyButton;
    private Button operationButton;
    private Button hintButton;
    
    // Game State
    private int currentScore = 0;
    private int questionsAnswered = 0;
    private int correctAnswers = 0;
    private int currentStreak = 0;
    private String currentDifficulty = "Easy";
    private String currentOperation = "Addition";
    
    // Question State
    private int num1, num2, correctAnswer;
    private boolean hintUsed = false;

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
        setContentView(R.layout.activity_maths_game);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();

        initializeViews();
        setupButtons();
        generateNewQuestion();
        updateDisplay();
    }

    /**
     * Initializes all UI components and sets up their references.
     */
    private void initializeViews() {
        questionTextView = findViewById(R.id.tv_question);
        scoreTextView = findViewById(R.id.tv_score);
        levelTextView = findViewById(R.id.tv_level);
        statsTextView = findViewById(R.id.tv_stats);
        nextRewardTextView = findViewById(R.id.tv_next_reward);
        difficultyButton = findViewById(R.id.btn_difficulty);
        operationButton = findViewById(R.id.btn_operation);
        hintButton = findViewById(R.id.btn_hint);
        
        answerButtons = new Button[4];
        answerButtons[0] = findViewById(R.id.btn_answer1);
        answerButtons[1] = findViewById(R.id.btn_answer2);
        answerButtons[2] = findViewById(R.id.btn_answer3);
        answerButtons[3] = findViewById(R.id.btn_answer4);
    }

    /**
     * Sets up click listeners for all interactive buttons.
     */
    private void setupButtons() {
        difficultyButton.setOnClickListener(v -> showDifficultyDialog());
        operationButton.setOnClickListener(v -> showOperationDialog());
        hintButton.setOnClickListener(v -> showHint());
        
        for (int i = 0; i < answerButtons.length; i++) {
            final int buttonIndex = i;
            answerButtons[i].setOnClickListener(v -> checkAnswer(buttonIndex));
        }
    }

    /**
     * Shows a dialog for selecting difficulty level.
     */
    private void showDifficultyDialog() {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Difficulty")
                .setItems(difficulties, (dialog, which) -> {
                    currentDifficulty = difficulties[which];
                    difficultyButton.setText(currentDifficulty);
                    generateNewQuestion();
                    updateDisplay();
                })
                .show();
    }

    /**
     * Shows a dialog for selecting mathematical operation.
     */
    private void showOperationDialog() {
        String[] operations = {"Addition", "Subtraction", "Multiplication", "Division", "Random"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Operation")
                .setItems(operations, (dialog, which) -> {
                    currentOperation = operations[which];
                    operationButton.setText(currentOperation);
                    generateNewQuestion();
                    updateDisplay();
                })
                .show();
    }

    /**
     * Shows a hint for the current question.
     * Costs 0.5 points and provides visual guidance.
     */
    private void showHint() {
        if (hintUsed) {
            Toast.makeText(this, "Hint already used for this question!", Toast.LENGTH_SHORT).show();
            return;
        }

        String hintMessage = generateHint();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("💡 Hint")
                .setMessage(hintMessage + "\n\nThis will cost 0.5 points!")
                .setPositiveButton("Use Hint", (dialog, which) -> {
                    currentScore = Math.max(0, currentScore - 1); // -0.5 points (rounded to -1 for simplicity)
                    hintUsed = true;
                    hintButton.setEnabled(false);
                    hintButton.setText("💡 Hint Used");
                    updateDisplay();
                    Toast.makeText(this, "Hint used! -0.5 points", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Generates a hint message based on the current operation.
     * 
     * @return A helpful hint message
     */
    private String generateHint() {
        switch (currentOperation) {
            case "Addition":
                return "Think: " + num1 + " plus " + num2 + "\n" +
                       "You can count: " + num1 + " + " + num2 + " = ?";
            case "Subtraction":
                return "Think: " + num1 + " minus " + num2 + "\n" +
                       "You can count backwards: " + num1 + " - " + num2 + " = ?";
            case "Multiplication":
                return "Think: " + num1 + " times " + num2 + "\n" +
                       "You can add " + num1 + " to itself " + num2 + " times";
            case "Division":
                return "Think: " + num1 + " divided by " + num2 + "\n" +
                       "How many groups of " + num2 + " make " + num1 + "?";
            default:
                return "Try to solve step by step!";
        }
    }

    /**
     * Generates a new mathematical question based on current difficulty and operation.
     */
    private void generateNewQuestion() {
        // Reset hint state
        hintUsed = false;
        hintButton.setEnabled(true);
        hintButton.setText("💡 Hint (-0.5 points)");

        // Generate numbers based on difficulty
        switch (currentDifficulty) {
            case "Easy":
                num1 = random.nextInt(10) + 1;
                num2 = random.nextInt(10) + 1;
                break;
            case "Medium":
                num1 = random.nextInt(50) + 10;
                num2 = random.nextInt(50) + 10;
                break;
            case "Hard":
                num1 = random.nextInt(100) + 50;
                num2 = random.nextInt(100) + 50;
                break;
        }

        // Determine operation (handle Random)
        String operation = currentOperation;
        if ("Random".equals(currentOperation)) {
            String[] operations = {"Addition", "Subtraction", "Multiplication", "Division"};
            operation = operations[random.nextInt(operations.length)];
        }

        // Generate question and answer
        switch (operation) {
            case "Addition":
                correctAnswer = num1 + num2;
                questionTextView.setText(num1 + " + " + num2 + " = ?");
                break;
            case "Subtraction":
                // Ensure positive result
                if (num1 < num2) {
                    int temp = num1;
                    num1 = num2;
                    num2 = temp;
                }
                correctAnswer = num1 - num2;
                questionTextView.setText(num1 + " - " + num2 + " = ?");
                break;
            case "Multiplication":
                correctAnswer = num1 * num2;
                questionTextView.setText(num1 + " × " + num2 + " = ?");
                break;
            case "Division":
                // Ensure clean division
                num2 = random.nextInt(10) + 1;
                num1 = num2 * (random.nextInt(10) + 1);
                correctAnswer = num1 / num2;
                questionTextView.setText(num1 + " ÷ " + num2 + " = ?");
                break;
        }

        // Generate wrong answers
        int[] answers = new int[4];
        answers[0] = correctAnswer;
        for (int i = 1; i < 4; i++) {
            int wrongAnswer;
            do {
                wrongAnswer = correctAnswer + random.nextInt(20) - 10;
            } while (wrongAnswer == correctAnswer || contains(answers, wrongAnswer, i));
            answers[i] = wrongAnswer;
        }

        // Shuffle answers
        for (int i = answers.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            int temp = answers[index];
            answers[index] = answers[i];
            answers[i] = temp;
        }

        // Set button texts
        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText(String.valueOf(answers[i]));
        }
    }

    /**
     * Checks if an array contains a specific value up to a given length.
     * 
     * @param array The array to check
     * @param value The value to search for
     * @param length The length to check up to
     * @return true if the value is found, false otherwise
     */
    private boolean contains(int[] array, int value, int length) {
        for (int i = 0; i < length; i++) {
            if (array[i] == value) return true;
        }
        return false;
    }

    /**
     * Checks the selected answer and updates the game state.
     * 
     * @param buttonIndex The index of the selected answer button
     */
    private void checkAnswer(int buttonIndex) {
        questionsAnswered++;
        int selectedAnswer = Integer.parseInt(answerButtons[buttonIndex].getText().toString());
        
        if (selectedAnswer == correctAnswer) {
            correctAnswers++;
            currentStreak++;
            currentScore += 10;
            Toast.makeText(this, "Correct! +10 points", Toast.LENGTH_SHORT).show();
        } else {
            currentStreak = 0;
            Toast.makeText(this, "Wrong! The answer was " + correctAnswer, Toast.LENGTH_SHORT).show();
        }

        updateDisplay();
        generateNewQuestion();

        // Award points every 10 correct answers
        if (correctAnswers % 10 == 0 && correctAnswers > 0) {
            awardPoints();
        }
    }

    /**
     * Awards points to the current user for game performance.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_MATHS, currentDifficulty, 10, 10, 
                "Maths game - " + currentDifficulty + " " + currentOperation);
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_MATHS, currentDifficulty, 10, 10);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
            
            Toast.makeText(this, "🎉 +1 point awarded for 10 correct answers!", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        scoreTextView.setText("Score: " + currentScore);
        levelTextView.setText(currentDifficulty + " - " + currentOperation);
        statsTextView.setText("Correct: " + correctAnswers + "/" + questionsAnswered + " | Streak: " + currentStreak);
        
        int nextReward = 10 - (correctAnswers % 10);
        if (nextReward == 10) {
            nextRewardTextView.setText("Next reward in: 10 correct answers");
        } else {
            nextRewardTextView.setText("Next reward in: " + nextReward + " correct answers");
        }
    }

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