package com.jdscott.rewards.rewards;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.rewards.RewardsEngine;

public class RewardsActivity extends AppCompatActivity {
    private RewardsEngine rewardsEngine;
    private SharedPreferences preferences;
    private TextView totalPointsTextView;
    private TextView euroBalanceTextView;
    private TextView weeklyCashTextView;
    private Button cashRedeemButton;
    private Button toyRedeemButton;
    private Button randomButton;
    private TextView appreciationTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rewards);

        rewardsEngine = new RewardsEngine(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        totalPointsTextView = findViewById(R.id.tv_total_points);
        euroBalanceTextView = findViewById(R.id.tv_euro_balance);
        weeklyCashTextView = findViewById(R.id.tv_weekly_cash);
        cashRedeemButton = findViewById(R.id.btn_cash_redeem);
        toyRedeemButton = findViewById(R.id.btn_toy_redeem);
        randomButton = findViewById(R.id.btn_random);
        appreciationTextView = findViewById(R.id.tv_appreciation);

        cashRedeemButton.setOnClickListener(v -> showCashRedeemDialog());
        toyRedeemButton.setOnClickListener(v -> showToyRedeemDialog());
        randomButton.setOnClickListener(v -> showRandomDialog());

        // Load rewards info in background thread
        loadRewardsInfo();
    }

    private void loadRewardsInfo() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            // Run database operations in background thread
            new Thread(() -> {
                int totalPoints = rewardsEngine.getTotalPoints(childId);
                double euroBalance = rewardsEngine.getEuroBalance(childId);
                double weeklyCash = rewardsEngine.getWeeklyCashAvailable(childId);

                // Update UI on main thread
                runOnUiThread(() -> {
                    totalPointsTextView.setText("Total Points: " + totalPoints + " 🎯");
                    euroBalanceTextView.setText("Euro Balance: €" + String.format("%.2f", euroBalance) + " 💰");
                    weeklyCashTextView.setText("Weekly Cash Available: €" + String.format("%.2f", weeklyCash) + " 💸");

                    // Disable cash redeem button if no weekly cash available
                    cashRedeemButton.setEnabled(weeklyCash > 0);
                    
                    // Show appreciation message based on points
                    showAppreciationMessage(totalPoints);
                });
            }).start();
        }
    }

    private void showCashRedeemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_cash_redeem, null);
        
        EditText amountInput = dialogView.findViewById(R.id.et_cash_amount);
        Button redeemButton = dialogView.findViewById(R.id.btn_redeem_cash);

        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Redeem Cash")
                .setCancelable(true)
                .create();

        redeemButton.setOnClickListener(v -> {
            String amountStr = amountInput.getText().toString();
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
                
                // Run database operations in background thread
                new Thread(() -> {
                    boolean canRedeem = rewardsEngine.canRedeemCash(childId, amount);
                    
                    runOnUiThread(() -> {
                        if (canRedeem) {
                            rewardsEngine.redeemCash(childId, amount, "Cash redemption");
                            dialog.dismiss();
                            loadRewardsInfo();
                            Toast.makeText(RewardsActivity.this, "Cash redeemed successfully!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(RewardsActivity.this, "Amount exceeds weekly limit", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showToyRedeemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_toy_redeem, null);
        
        EditText toyNameInput = dialogView.findViewById(R.id.et_toy_name);
        EditText toyValueInput = dialogView.findViewById(R.id.et_toy_value);
        Button redeemButton = dialogView.findViewById(R.id.btn_redeem_toy);

        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Redeem Toy")
                .setCancelable(true)
                .create();

        redeemButton.setOnClickListener(v -> {
            String toyName = toyNameInput.getText().toString().trim();
            String toyValueStr = toyValueInput.getText().toString();

            if (toyName.isEmpty() || toyValueStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double toyValue = Double.parseDouble(toyValueStr);
                int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
                
                // Run database operations in background thread
                new Thread(() -> {
                    int totalPoints = rewardsEngine.getTotalPoints(childId);
                    int requiredPoints = (int) (toyValue * Constants.POINTS_PER_EURO);

                    runOnUiThread(() -> {
                        if (totalPoints >= requiredPoints) {
                            rewardsEngine.redeemToy(childId, toyName, toyValue, "Toy redemption: " + toyName);
                            dialog.dismiss();
                            loadRewardsInfo();
                            Toast.makeText(RewardsActivity.this, "Toy redeemed successfully!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(RewardsActivity.this, "Not enough points for this toy", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRewardsInfo();
    }

    /**
     * Shows an appreciation message based on the child's total points.
     * 
     * @param totalPoints The child's total points
     */
    private void showAppreciationMessage(int totalPoints) {
        String message;
        if (totalPoints >= 100) {
            message = "🌟 You're absolutely amazing! Keep up the fantastic work! 🌟";
        } else if (totalPoints >= 50) {
            message = "🎉 You're doing great! You're making us so proud! 🎉";
        } else if (totalPoints >= 20) {
            message = "👍 Well done! You're learning and growing every day! 👍";
        } else if (totalPoints >= 10) {
            message = "💫 Good start! Keep going, you're doing wonderful! 💫";
        } else {
            message = "✨ Welcome! Let's start earning some points together! ✨";
        }
        appreciationTextView.setText(message);
    }

    /**
     * Shows a dialog with random chore and game suggestions.
     */
    private void showRandomDialog() {
        String[] chores = {
            "Clean your room", "Help with dishes", "Feed the pet", "Make your bed",
            "Read a book", "Do homework", "Brush teeth", "Tidy toys",
            "Help with laundry", "Set the table", "Water plants", "Be kind to siblings"
        };
        
        String[] games = {
            "Maths Game", "Spellings Game", "Chores", "Maze Game", "Shooter Game", "Hangman Game"
        };
        
        String randomChore = chores[(int) (Math.random() * chores.length)];
        String randomGame = games[(int) (Math.random() * games.length)];
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🎲 Random Challenge")
                .setMessage("Here's a random challenge for you:\n\n" +
                           "📝 Chore: " + randomChore + "\n" +
                           "🎮 Game: " + randomGame + "\n\n" +
                           "Complete both to earn extra points!")
                .setPositiveButton("Accept Challenge", (dialog, which) -> {
                    Toast.makeText(this, "Great! Go complete your challenge!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Maybe Later", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        rewardsEngine.shutdown();
    }
} 