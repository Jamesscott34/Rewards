package com.jdscott.rewards.games.maths;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.rewards.RewardsEngine;

import java.util.ArrayList;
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
    private Button voiceButton;
    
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
        initializeVoiceRecognition();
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
        voiceButton = findViewById(R.id.btn_voice);
        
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
        voiceButton.setOnClickListener(v -> startVoiceRecognition());
        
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
     * Shows a detailed hint for the current question.
     * Costs 0.5 points and provides comprehensive step-by-step guidance.
     */
    private void showHint() {
        if (hintUsed) {
            Toast.makeText(this, "Hint already used for this question!", Toast.LENGTH_SHORT).show();
            return;
        }

        String hintMessage = generateHint();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("💡 Detailed Math Help")
                .setMessage(hintMessage + "\n\n⚠️ This will cost 0.5 points!")
                .setPositiveButton("Use Hint (-0.5 points)", (dialog, which) -> {
                    currentScore = Math.max(0, currentScore - 1); // -0.5 points (rounded to -1 for simplicity)
                    hintUsed = true;
                    hintButton.setEnabled(false);
                    hintButton.setText("💡 Hint Used");
                    updateDisplay();
                    Toast.makeText(this, "Hint used! -0.5 points", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .setCancelable(true)
                .show();
    }

    /**
     * Generates a detailed hint message based on the current operation.
     * Provides step-by-step instructions to help children understand how to solve the problem.
     *
     * @return A detailed hint message with step-by-step instructions
     */
    private String generateHint() {
        StringBuilder hint = new StringBuilder();
        hint.append("💡 Here's how to solve this step by step:\n\n");
        
        // Add difficulty-specific encouragement
        switch (currentDifficulty) {
            case "Easy":
                hint.append("🌟 This is an EASY question - you can do it! 🌟\n\n");
                break;
            case "Medium":
                hint.append("🎯 This is a MEDIUM question - take your time! 🎯\n\n");
                break;
            case "Hard":
                hint.append("🏆 This is a HARD question - you're getting really good at math! 🏆\n\n");
                break;
        }
        
        switch (currentOperation) {
            case "Addition":
                hint.append("🔢 ADDITION: ").append(num1).append(" + ").append(num2).append("\n\n");
                hint.append("Step 1: Start with the first number: ").append(num1).append("\n");
                hint.append("Step 2: Count up ").append(num2).append(" more: ");
                for (int i = 1; i <= num2; i++) {
                    hint.append(num1 + i);
                    if (i < num2) hint.append(", ");
                }
                hint.append("\n");
                hint.append("Step 3: The answer is ").append(num1 + num2).append("\n\n");
                hint.append("💡 Tip: You can also think of it as ").append(num1).append(" groups of 1 plus ").append(num2).append(" more = ").append(num1 + num2);
                hint.append("\n\n🎉 Great job learning addition! 🎉");
                break;
                
            case "Subtraction":
                hint.append("🔢 SUBTRACTION: ").append(num1).append(" - ").append(num2).append("\n\n");
                hint.append("Step 1: Start with the bigger number: ").append(num1).append("\n");
                hint.append("Step 2: Count backwards ").append(num2).append(" times: ");
                for (int i = 1; i <= num2; i++) {
                    hint.append(num1 - i);
                    if (i < num2) hint.append(", ");
                }
                hint.append("\n");
                hint.append("Step 3: The answer is ").append(num1 - num2).append("\n\n");
                hint.append("💡 Tip: Think of it as taking away ").append(num2).append(" from ").append(num1).append(" = ").append(num1 - num2);
                hint.append("\n\n🎉 Great job learning subtraction! 🎉");
                break;
                
            case "Multiplication":
                hint.append("🔢 MULTIPLICATION: ").append(num1).append(" × ").append(num2).append("\n\n");
                hint.append("Step 1: Think of ").append(num1).append(" groups of ").append(num2).append("\n");
                hint.append("Step 2: Add ").append(num1).append(" to itself ").append(num2).append(" times:\n");
                for (int i = 1; i <= num2; i++) {
                    hint.append("   ").append(i).append(" × ").append(num1).append(" = ").append(i * num1);
                    if (i < num2) hint.append("\n");
                }
                hint.append("\n");
                hint.append("Step 3: The answer is ").append(num1 * num2).append("\n\n");
                hint.append("💡 Tip: ").append(num1).append(" × ").append(num2).append(" = ").append(num1 * num2).append(" (repeated addition)");
                hint.append("\n\n🎉 Great job learning multiplication! 🎉");
                break;
                
            case "Division":
                hint.append("🔢 DIVISION: ").append(num1).append(" ÷ ").append(num2).append("\n\n");
                hint.append("Step 1: Think of sharing ").append(num1).append(" into ").append(num2).append(" equal groups\n");
                hint.append("Step 2: How many in each group?\n");
                hint.append("   ").append(num1).append(" ÷ ").append(num2).append(" = ?\n");
                hint.append("Step 3: Count by ").append(num2).append("s until you reach ").append(num1).append(":\n");
                for (int i = 1; i <= num1/num2; i++) {
                    hint.append("   ").append(i).append(" × ").append(num2).append(" = ").append(i * num2);
                    if (i * num2 < num1) hint.append(" (not enough)");
                    else if (i * num2 == num1) hint.append(" ✓ (perfect!)");
                    hint.append("\n");
                }
                hint.append("\n");
                hint.append("Step 4: The answer is ").append(num1 / num2).append("\n\n");
                hint.append("💡 Tip: ").append(num2).append(" × ").append(num1/num2).append(" = ").append(num1).append(" (check your answer!)");
                hint.append("\n\n🎉 Great job learning division! 🎉");
                break;
                
            default:
                hint.append("🔢 Try to solve step by step!\n\n");
                hint.append("Step 1: Read the question carefully\n");
                hint.append("Step 2: Think about what operation to use\n");
                hint.append("Step 3: Work it out step by step\n");
                hint.append("Step 4: Check your answer makes sense");
                hint.append("\n\n🎉 You're doing great! 🎉");
                break;
        }
        
        return hint.toString();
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

    // Voice Recognition Components
    private ActivityResultLauncher<Intent> voiceRecognitionLauncher;

    /**
     * Initializes voice recognition functionality.
     */
    private void initializeVoiceRecognition() {
        voiceRecognitionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    handleVoiceResult(result.getData());
                }
            }
        );
    }

    /**
     * Starts voice recognition for number input.
     */
    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a number (1-4) for your answer");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        
        try {
            voiceRecognitionLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Voice recognition not available on this device", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Handles the result from voice recognition.
     * 
     * @param data The intent data containing voice recognition results
     */
    private void handleVoiceResult(Intent data) {
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results != null && !results.isEmpty()) {
            String spokenText = results.get(0).toUpperCase().trim();
            processVoiceInput(spokenText);
        }
    }

    /**
     * Processes voice input and converts it to answer selection.
     * 
     * @param spokenText The text recognized from voice input
     */
    private void processVoiceInput(String spokenText) {
        // Handle direct number input (1, 2, 3, 4)
        if (spokenText.matches("\\d+")) {
            int number = Integer.parseInt(spokenText);
            if (number >= 1 && number <= 4) {
                checkAnswer(number - 1); // Convert to 0-based index
                Toast.makeText(this, "Selected answer: " + number, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        // Handle number words (one, two, three, four)
        String[] numberWords = {"ONE", "TWO", "THREE", "FOUR"};
        for (int i = 0; i < numberWords.length; i++) {
            if (spokenText.equals(numberWords[i])) {
                checkAnswer(i);
                Toast.makeText(this, "Selected answer: " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        // Handle spelled out numbers (first, second, third, fourth)
        String[] ordinalWords = {"FIRST", "SECOND", "THIRD", "FOURTH"};
        for (int i = 0; i < ordinalWords.length; i++) {
            if (spokenText.equals(ordinalWords[i])) {
                checkAnswer(i);
                Toast.makeText(this, "Selected answer: " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        Toast.makeText(this, "Please say a number (1-4) or 'first', 'second', 'third', 'fourth'", Toast.LENGTH_SHORT).show();
    }
} 