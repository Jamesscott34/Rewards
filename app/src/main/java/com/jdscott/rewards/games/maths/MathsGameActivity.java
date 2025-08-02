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

public class MathsGameActivity extends AppCompatActivity {
    private AppDatabase database;
    private SharedPreferences preferences;
    private RewardsEngine rewardsEngine;
    private Random random;
    
    private TextView questionTextView;
    private TextView scoreTextView;
    private TextView levelTextView;
    private Button[] answerButtons;
    private Button difficultyButton;
    
    private int currentScore = 0;
    private int questionsAnswered = 0;
    private int correctAnswers = 0;
    private String currentDifficulty = Constants.DIFFICULTY_BEGINNER;
    private String currentOperation = Constants.MATH_ADDITION;
    
    private int num1, num2, correctAnswer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maths_game);

        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();

        initializeViews();
        setupButtons();
        generateNewQuestion();
    }

    private void initializeViews() {
        questionTextView = findViewById(R.id.tv_question);
        scoreTextView = findViewById(R.id.tv_score);
        levelTextView = findViewById(R.id.tv_level);
        difficultyButton = findViewById(R.id.btn_difficulty);
        
        answerButtons = new Button[4];
        answerButtons[0] = findViewById(R.id.btn_answer1);
        answerButtons[1] = findViewById(R.id.btn_answer2);
        answerButtons[2] = findViewById(R.id.btn_answer3);
        answerButtons[3] = findViewById(R.id.btn_answer4);
    }

    private void setupButtons() {
        difficultyButton.setOnClickListener(v -> showDifficultyDialog());
        
        for (int i = 0; i < answerButtons.length; i++) {
            final int buttonIndex = i;
            answerButtons[i].setOnClickListener(v -> checkAnswer(buttonIndex));
        }
    }

    private void showDifficultyDialog() {
        String[] difficulties = {"Beginner", "Medium", "Hard"};
        String[] operations = {"Addition", "Subtraction", "Multiplication", "Division"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Difficulty & Operation");
        
        String[] options = new String[difficulties.length + operations.length];
        for (int i = 0; i < difficulties.length; i++) {
            options[i] = "Difficulty: " + difficulties[i];
        }
        for (int i = 0; i < operations.length; i++) {
            options[difficulties.length + i] = "Operation: " + operations[i];
        }
        
        builder.setItems(options, (dialog, which) -> {
            if (which < difficulties.length) {
                switch (which) {
                    case 0:
                        currentDifficulty = Constants.DIFFICULTY_BEGINNER;
                        break;
                    case 1:
                        currentDifficulty = Constants.DIFFICULTY_MEDIUM;
                        break;
                    case 2:
                        currentDifficulty = Constants.DIFFICULTY_HARD;
                        break;
                }
            } else {
                switch (which - difficulties.length) {
                    case 0:
                        currentOperation = Constants.MATH_ADDITION;
                        break;
                    case 1:
                        currentOperation = Constants.MATH_SUBTRACTION;
                        break;
                    case 2:
                        currentOperation = Constants.MATH_MULTIPLICATION;
                        break;
                    case 3:
                        currentOperation = Constants.MATH_DIVISION;
                        break;
                }
            }
            updateLevelDisplay();
            generateNewQuestion();
        });
        
        builder.show();
    }

    private void generateNewQuestion() {
        switch (currentDifficulty) {
            case Constants.DIFFICULTY_BEGINNER:
                num1 = random.nextInt(10) + 1;
                num2 = random.nextInt(10) + 1;
                break;
            case Constants.DIFFICULTY_MEDIUM:
                num1 = random.nextInt(50) + 10;
                num2 = random.nextInt(50) + 10;
                break;
            case Constants.DIFFICULTY_HARD:
                num1 = random.nextInt(100) + 50;
                num2 = random.nextInt(100) + 50;
                break;
        }

        switch (currentOperation) {
            case Constants.MATH_ADDITION:
                correctAnswer = num1 + num2;
                questionTextView.setText(num1 + " + " + num2 + " = ?");
                break;
            case Constants.MATH_SUBTRACTION:
                correctAnswer = num1 - num2;
                questionTextView.setText(num1 + " - " + num2 + " = ?");
                break;
            case Constants.MATH_MULTIPLICATION:
                correctAnswer = num1 * num2;
                questionTextView.setText(num1 + " × " + num2 + " = ?");
                break;
            case Constants.MATH_DIVISION:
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

        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText(String.valueOf(answers[i]));
        }
    }

    private boolean contains(int[] array, int value, int length) {
        for (int i = 0; i < length; i++) {
            if (array[i] == value) return true;
        }
        return false;
    }

    private void checkAnswer(int buttonIndex) {
        questionsAnswered++;
        int selectedAnswer = Integer.parseInt(answerButtons[buttonIndex].getText().toString());
        
        if (selectedAnswer == correctAnswer) {
            correctAnswers++;
            currentScore += 10;
            Toast.makeText(this, "Correct! +10 points", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Wrong! The answer was " + correctAnswer, Toast.LENGTH_SHORT).show();
        }

        updateScoreDisplay();
        generateNewQuestion();

        // Award points every 10 correct answers
        if (correctAnswers % 10 == 0 && correctAnswers > 0) {
            awardPoints();
        }
    }

    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_MATHS, currentDifficulty, 10, 10, 
                "Maths game - " + currentDifficulty + " " + currentOperation);
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_MATHS, currentDifficulty, 10, 10);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
        }
    }

    private void updateScoreDisplay() {
        scoreTextView.setText("Score: " + currentScore + " | Correct: " + correctAnswers + "/" + questionsAnswered);
    }

    private void updateLevelDisplay() {
        levelTextView.setText("Level: " + currentDifficulty + " | Operation: " + currentOperation);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        rewardsEngine.shutdown();
    }
} 