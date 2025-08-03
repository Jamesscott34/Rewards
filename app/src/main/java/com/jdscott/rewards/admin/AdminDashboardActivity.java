/**
 * Admin Dashboard Activity for Children's Rewards App
 * 
 * This activity provides the main interface for admin users to manage child accounts.
 * It displays a list of all child accounts, allows creation of new child accounts,
 * and provides navigation to view detailed information about each child.
 * 
 * The activity uses RecyclerView to display child accounts efficiently and
 * provides dialog-based child account creation with validation.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.admin;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jdscott.rewards.R;
import com.jdscott.rewards.MainActivity;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.Child;
import com.jdscott.rewards.utils.SecurityUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for admin dashboard and child account management.
 * Provides interface for viewing and creating child accounts.
 */
public class AdminDashboardActivity extends AppCompatActivity {
    
    /** Database instance for child account operations */
    private AppDatabase database;
    
    /** Shared preferences for session management */
    private SharedPreferences preferences;
    
    /** RecyclerView for displaying child accounts */
    private RecyclerView childrenRecyclerView;
    
    /** Adapter for the children RecyclerView */
    private ChildrenAdapter childrenAdapter;
    
    /** List of child accounts to display */
    private List<Child> childrenList;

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
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize database and preferences
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        // Initialize UI components
        Button addChildButton = findViewById(R.id.btn_add_child);
        Button logoutButton = findViewById(R.id.btn_logout);
        childrenRecyclerView = findViewById(R.id.rv_children);

        // Set up RecyclerView
        childrenList = new ArrayList<>();
        childrenAdapter = new ChildrenAdapter(childrenList, this);
        childrenRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        childrenRecyclerView.setAdapter(childrenAdapter);

        // Set up button click listeners
        addChildButton.setOnClickListener(v -> showAddChildDialog());
        logoutButton.setOnClickListener(v -> logout());
        
        // Set up dictionary management button
        Button dictionaryButton = findViewById(R.id.btn_dictionary_management);
        dictionaryButton.setOnClickListener(v -> openDictionaryManagement());
        
        // Set activity title to be more family-friendly
        setTitle("Parent Dashboard");

        // Load child accounts
        loadChildren();
        
        // Debug: Show total children count
        new Thread(() -> {
            try {
                int childCount = database.childDao().getChildCount();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Total children in database: " + childCount, Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    /**
     * Loads all child accounts from the database and updates the RecyclerView.
     * Performs database operations in background thread.
     */
    private void loadChildren() {
        new Thread(() -> {
            try {
                List<Child> children = database.childDao().getAllChildrenSync();
                runOnUiThread(() -> {
                    childrenList.clear();
                    if (children != null) {
                        childrenList.addAll(children);
                        Toast.makeText(AdminDashboardActivity.this, "Loaded " + children.size() + " children", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "No children found", Toast.LENGTH_SHORT).show();
                    }
                    childrenAdapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(AdminDashboardActivity.this, "Error loading children: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    /**
     * Shows a dialog for creating a new child account.
     * Validates input and creates the account in the database.
     */
    private void showAddChildDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_child, null);
        
        // Get references to dialog views
        EditText nameInput = dialogView.findViewById(R.id.et_child_name);
        EditText passwordInput = dialogView.findViewById(R.id.et_child_password);
        EditText confirmPasswordInput = dialogView.findViewById(R.id.et_child_confirm_password);
        Button createButton = dialogView.findViewById(R.id.btn_create_child);

        // Create dialog
        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Add New Child Account")
                .setCancelable(true)
                .create();

        // Set up create button click listener
        createButton.setOnClickListener(v -> {
            // Get input values
            String name = nameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();

            // Validate input fields
            if (name.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password confirmation
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password strength
            if (password.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create child account with hashed password
            String hashedPassword = SecurityUtils.hashPassword(password);
            Child child = new Child(name, hashedPassword);
            
            // Insert child account in background thread
            new Thread(() -> {
                try {
                    database.childDao().insert(child);
                    runOnUiThread(() -> {
                        dialog.dismiss();
                        loadChildren();
                        Toast.makeText(AdminDashboardActivity.this, "Child account created successfully! Name: " + name, Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        Toast.makeText(AdminDashboardActivity.this, "Error creating child account: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });

        dialog.show();
    }

    /**
     * Logs out the current admin user and returns to the main activity.
     * Clears session data and resets the activity stack.
     */
    private void logout() {
        // Clear session data
        preferences.edit()
                .remove(Constants.PREF_CURRENT_USER_ID)
                .remove(Constants.PREF_CURRENT_USER_TYPE)
                .apply();

        // Navigate to main activity and clear activity stack
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Handles the back button press to return to login screen.
     */
    @Override
    public void onBackPressed() {
        // Clear session data
        preferences.edit()
                .remove(Constants.PREF_CURRENT_USER_ID)
                .remove(Constants.PREF_CURRENT_USER_TYPE)
                .apply();

        // Navigate to main activity and clear activity stack
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Navigates to the child details activity for the specified child.
     * 
     * @param child The child account to view details for
     */
    public void viewChildDetails(Child child) {
        Intent intent = new Intent(this, ChildDetailsActivity.class);
        intent.putExtra("child_id", child.getId());
        intent.putExtra("child_name", child.getName());
        startActivity(intent);
    }

    /**
     * Opens the dictionary management activity.
     */
    private void openDictionaryManagement() {
        Intent intent = new Intent(this, DictionaryManagementActivity.class);
        startActivity(intent);
    }

    /**
     * Deletes a child account from the database.
     * Shows confirmation dialog before deletion.
     * 
     * @param child The child account to delete
     */
    public void deleteChild(Child child) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Child Account")
                .setMessage("Are you sure you want to delete " + child.getName() + "? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        try {
                            database.childDao().deleteChild(child.getId());
                            runOnUiThread(() -> {
                                loadChildren();
                                Toast.makeText(AdminDashboardActivity.this, 
                                    "Child account deleted: " + child.getName(), Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                Toast.makeText(AdminDashboardActivity.this, 
                                    "Error deleting child: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
} 