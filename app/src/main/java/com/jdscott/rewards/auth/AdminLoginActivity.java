/**
 * Admin Login Activity for Children's Rewards App
 * 
 * This activity handles the authentication process for admin users.
 * It provides a login form with username and password fields, validates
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
import com.jdscott.rewards.admin.AdminDashboardActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Admin;
import com.jdscott.rewards.utils.SecurityUtils;

/**
 * Activity for admin user authentication and login.
 * Provides secure login functionality with session management.
 */
public class AdminLoginActivity extends AppCompatActivity {
    
    /** Database instance for admin authentication */
    private AppDatabase database;
    
    /** Shared preferences for session management */
    private SharedPreferences preferences;
    
    /** Username input field */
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
        setContentView(R.layout.activity_admin_login);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Initialize UI components
        usernameInput = findViewById(R.id.et_admin_username);
        passwordInput = findViewById(R.id.et_admin_password);
        loginButton = findViewById(R.id.btn_admin_login);

        // Set up login button click listener
        loginButton.setOnClickListener(v -> attemptLogin());
        
        // Set activity title to be more family-friendly
        setTitle("Parent Login");
    }

    /**
     * Attempts to authenticate the admin user with provided credentials.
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
            // Query database for admin account
            Admin admin = database.adminDao().getAdminByUsername(username);
            
            // Handle result on UI thread
            runOnUiThread(() -> {
                if (admin != null && SecurityUtils.verifyPassword(password, admin.getPasswordHash())) {
                    // Login successful - save session state
                    preferences.edit()
                            .putInt(Constants.PREF_CURRENT_USER_ID, admin.getId())
                            .putString(Constants.PREF_CURRENT_USER_TYPE, "ADMIN")
                            .apply();

                    // Navigate to admin dashboard
                    Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Login failed - show error message
                    Toast.makeText(AdminLoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
} 