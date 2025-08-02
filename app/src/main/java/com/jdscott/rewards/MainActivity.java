/**
 * Main Activity for Children's Rewards App
 * 
 * This is the entry point of the application that handles:
 * - First-time app launch detection and admin account creation
 * - Navigation to login options (Admin or Child)
 * - Initial app setup and database initialization
 * 
 * The app follows a forced admin setup pattern where the first user
 * must create an admin account before any child accounts can be managed.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.auth.AdminLoginActivity;
import com.jdscott.rewards.auth.ChildLoginActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Admin;
import com.jdscott.rewards.utils.SecurityUtils;

/**
 * Main activity that serves as the application entry point.
 * Handles first-time setup and navigation to appropriate login screens.
 */
public class MainActivity extends AppCompatActivity {
    /** Database instance for data persistence */
    private AppDatabase database;
    /** Shared preferences for app configuration storage */
    private SharedPreferences preferences;

    /**
     * Called when the activity is first created.
     * Initializes the database, preferences, and checks if this is the first launch.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Check if this is the first time launching the app
        checkFirstLaunch();
    }

    /**
     * Checks if this is the first launch of the app.
     * If it is, shows admin setup dialog. Otherwise, shows login options.
     */
    private void checkFirstLaunch() {
        boolean isFirstLaunch = preferences.getBoolean(Constants.PREF_FIRST_LAUNCH, true);
        
        if (isFirstLaunch) {
            // First time launch - create admin account
            showAdminSetupDialog();
        } else {
            // Not first launch - show login options
            showLoginOptions();
        }
    }

    /**
     * Shows a dialog for creating the initial admin account.
     * This dialog is only shown on the first app launch.
     * Validates input and creates a secure admin account.
     */
    private void showAdminSetupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_admin_setup, null);
        
        // Get references to dialog views
        EditText usernameInput = dialogView.findViewById(R.id.et_admin_username);
        EditText passwordInput = dialogView.findViewById(R.id.et_admin_password);
        EditText confirmPasswordInput = dialogView.findViewById(R.id.et_admin_confirm_password);
        Button createButton = dialogView.findViewById(R.id.btn_create_admin);

        // Create non-cancelable dialog
        AlertDialog dialog = builder.setView(dialogView)
                .setCancelable(false)
                .create();

        // Set up create button click listener
        createButton.setOnClickListener(v -> {
            // Get input values
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();

            // Validate input fields
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password confirmation
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password strength
            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create admin account with hashed password
            String hashedPassword = SecurityUtils.hashPassword(password);
            Admin admin = new Admin(username, hashedPassword);
            
            // Insert admin account in background thread
            new Thread(() -> {
                database.adminDao().insert(admin);
                runOnUiThread(() -> {
                    // Mark first launch as complete
                    preferences.edit()
                            .putBoolean(Constants.PREF_FIRST_LAUNCH, false)
                            .apply();
                    dialog.dismiss();
                    showLoginOptions();
                    Toast.makeText(MainActivity.this, "Admin account created successfully!", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });

        dialog.show();
    }

    /**
     * Shows the login options screen with buttons for Admin and Child login.
     * This screen is shown after first-time setup or on subsequent app launches.
     */
    private void showLoginOptions() {
        setContentView(R.layout.activity_login_options);
        
        // Get references to login buttons
        Button adminLoginButton = findViewById(R.id.btn_admin_login);
        Button childLoginButton = findViewById(R.id.btn_child_login);

        // Set up admin login button
        adminLoginButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminLoginActivity.class);
            startActivity(intent);
        });

        // Set up child login button
        childLoginButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChildLoginActivity.class);
            startActivity(intent);
        });
    }
} 