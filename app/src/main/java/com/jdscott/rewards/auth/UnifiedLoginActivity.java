/**
 * Unified Login Activity for Children's Rewards App
 * 
 * This activity provides a single login interface that automatically detects
 * whether the user is a parent (admin) or child based on database lookup.
 * It provides a clean, family-friendly login experience without requiring
 * users to choose between different login types.
 * 
 * The activity queries both admin and child tables to determine the user type
 * and routes them to the appropriate dashboard upon successful authentication.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.admin.AdminDashboardActivity;
import com.jdscott.rewards.child.ChildDashboardActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Admin;
import com.jdscott.rewards.data.entity.Child;
import com.jdscott.rewards.utils.SecurityUtils;

/**
 * Unified login activity that automatically detects user type.
 * Provides single login interface for both parents and children.
 */
public class UnifiedLoginActivity extends AppCompatActivity {
    
    /** Database instance for authentication */
    private AppDatabase database;
    
    /** Shared preferences for session management */
    private SharedPreferences preferences;
    
    /** Username/name input field */
    private EditText usernameInput;
    
    /** Password input field */
    private EditText passwordInput;
    
    /** Login button */
    private Button loginButton;

    /**
     * Called when the activity is first created.
     * Initializes the UI components and sets up event listeners.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unified_login);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Initialize UI components
        usernameInput = findViewById(R.id.et_username);
        passwordInput = findViewById(R.id.et_password);
        loginButton = findViewById(R.id.btn_login);

        // Set up login button click listener
        loginButton.setOnClickListener(v -> attemptLogin());
        
        // Set activity title
        setTitle("Login");
    }

    /**
     * Attempts to authenticate the user with provided credentials.
     * Checks both admin and child tables to determine user type.
     * Validates input fields, queries the database, and handles the login result.
     */
    private void attemptLogin() {
        // Get input values
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // Validate input fields
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Perform authentication in background thread
        new Thread(() -> {
            // First, try to find as admin (parent)
            Admin admin = database.adminDao().getAdminByUsername(username);
            
            if (admin != null && SecurityUtils.verifyPassword(password, admin.getPasswordHash())) {
                // Admin login successful
                runOnUiThread(() -> {
                    // Save session state
                    preferences.edit()
                            .putInt(Constants.PREF_CURRENT_USER_ID, admin.getId())
                            .putString(Constants.PREF_CURRENT_USER_TYPE, "ADMIN")
                            .apply();

                    // Navigate to admin dashboard
                    Intent intent = new Intent(UnifiedLoginActivity.this, AdminDashboardActivity.class);
                    startActivity(intent);
                    finish();
                });
                return;
            }
            
            // If not admin, try to find as child
            Child child = database.childDao().getChildByName(username);
            
            if (child != null && SecurityUtils.verifyPassword(password, child.getPasswordHash())) {
                // Child login successful
                runOnUiThread(() -> {
                    // Save session state
                    preferences.edit()
                            .putInt(Constants.PREF_CURRENT_USER_ID, child.getId())
                            .putString(Constants.PREF_CURRENT_USER_TYPE, "CHILD")
                            .apply();

                    // Navigate to child dashboard
                    Intent intent = new Intent(UnifiedLoginActivity.this, ChildDashboardActivity.class);
                    startActivity(intent);
                    finish();
                });
                return;
            }
            
            // Login failed - show error message
            runOnUiThread(() -> {
                Toast.makeText(UnifiedLoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }
} 