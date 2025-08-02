/**
 * Child Details Activity for Children's Rewards App
 * 
 * This activity displays detailed information about a specific child account,
 * including their current points balance, redemption history, and game statistics.
 * 
 * The activity is launched from the admin dashboard when an admin taps on a child
 * account to view their details and manage their rewards.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.admin;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.data.AppDatabase;

/**
 * Activity for displaying detailed information about a child account.
 * Shows points balance, redemption history, and game statistics.
 */
public class ChildDetailsActivity extends AppCompatActivity {
    
    /** Database instance for child data operations */
    private AppDatabase database;
    
    /** TextView for displaying child name */
    private TextView nameTextView;
    
    /** TextView for displaying total points */
    private TextView pointsTextView;
    
    /** TextView for displaying redemption history */
    private TextView historyTextView;

    /**
     * Called when the activity is first created.
     * Initializes the UI components and loads child data.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_details);

        // Initialize database
        database = AppDatabase.getInstance(this);

        // Initialize UI components
        nameTextView = findViewById(R.id.tv_child_name);
        pointsTextView = findViewById(R.id.tv_total_points);
        historyTextView = findViewById(R.id.tv_redemption_history);

        // Get child data from intent
        int childId = getIntent().getIntExtra("child_id", -1);
        String childName = getIntent().getStringExtra("child_name");

        if (childId != -1 && childName != null) {
            loadChildDetails(childId, childName);
        }
    }

    /**
     * Loads and displays the child's detailed information.
     * 
     * @param childId The ID of the child account
     * @param childName The name of the child
     */
    private void loadChildDetails(int childId, String childName) {
        // Display child name
        nameTextView.setText("Child: " + childName);
        
        // Load points and history in background thread
        new Thread(() -> {
            int totalPoints = database.pointsLedgerDao().getTotalPointsForChild(childId);
            
            runOnUiThread(() -> {
                pointsTextView.setText("Total Points: " + totalPoints + " 🎯");
                historyTextView.setText("Redemption history will be displayed here...");
            });
        }).start();
    }
} 