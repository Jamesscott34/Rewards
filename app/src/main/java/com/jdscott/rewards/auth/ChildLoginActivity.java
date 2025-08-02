/**
 * Child Login Activity for Children's Rewards App
 * 
 * This activity handles the authentication process for child users.
 * It provides a login form with name and password fields, validates
 * credentials against the database, and manages session state upon successful login.
 * 
 * The activity uses background threading for database operations and
 * provides user feedback for login attempts.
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
import com.jdscott.rewards.child.ChildDashboardActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Child;
import com.jdscott.rewards.utils.SecurityUtils;

/**
 * Activity for child user authentication and login.
 * Provides secure login functionality with session management.
 */
public class ChildLoginActivity extends AppCompatActivity {
    
    /** Database instance for child authentication */
    private AppDatabase database;
    
    /** Shared preferences for session management */
    private SharedPreferences preferences;
    
    /** Child name input field */
    private EditText nameInput;
    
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
        setContentView(R.layout.activity_child_login);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Initialize UI components
        nameInput = findViewById(R.id.et_child_name);
        passwordInput = findViewById(R.id.et_child_password);
        loginButton = findViewById(R.id.btn_child_login);

        // Set up login button click listener
        loginButton.setOnClickListener(v -> attemptLogin());
    }

    /**
     * Attempts to authenticate the child user with provided credentials.
     * Validates input fields, queries the database, and handles the login result.
     */
    private void attemptLogin() {
        // Get input values
        String name = nameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // Validate input fields
        if (name.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Perform authentication in background thread
        new Thread(() -> {
            // Query database for child account
            Child child = database.childDao().getChildByName(name);
            
            // Handle result on UI thread
            runOnUiThread(() -> {
                if (child == null) {
                    // Child not found - show debug message
                    Toast.makeText(ChildLoginActivity.this, "Child not found: " + name, Toast.LENGTH_LONG).show();
                } else if (!SecurityUtils.verifyPassword(password, child.getPasswordHash())) {
                    // Password doesn't match - show debug message
                    Toast.makeText(ChildLoginActivity.this, "Password incorrect for: " + name, Toast.LENGTH_LONG).show();
                } else {
                    // Login successful - save session state
                    preferences.edit()
                            .putInt(Constants.PREF_CURRENT_USER_ID, child.getId())
                            .putString(Constants.PREF_CURRENT_USER_TYPE, "CHILD")
                            .apply();

                    // Navigate to child dashboard
                    Intent intent = new Intent(ChildLoginActivity.this, ChildDashboardActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        }).start();
    }
} 