package com.example.warehouseinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;

// Activity responsible for user authentication and managing session entry.
// Provides login validation, automatic session restoration, and navigation to registration.
public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText usernameInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge support for modern UI rendering
        EdgeToEdge.enable(this);
        
        // Ensure content avoids being obscured by display cutouts (notches)
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);

        // Initialize database helper to verify user credentials
        dbHelper = new DatabaseHelper(this);

        // Session management: Check if a user is already logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (prefs.contains("current_user")) {
            String role = prefs.getString("user_role", "user");
            
            // Security requirement: Administrative sessions should not persist for safety
            if ("admin".equals(role)) {
                prefs.edit().clear().apply();
            } else {
                // For standard users, restore the session and skip the login screen
                String currentUser = prefs.getString("current_user", "User");
                Toast.makeText(this, getString(R.string.session_restored, currentUser), Toast.LENGTH_SHORT).show();
                navigateToMain();
                return;
            }
        }

        // Internal setup: Ensure at least one administrator account exists in the database
        dbHelper.ensureAdminExists();

        // Load the login screen layout
        setContentView(R.layout.activity_login);

        // Adjust layout padding to account for system bars (status/nav bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginCoordinator), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Initialize UI component references
        Button loginButton = findViewById(R.id.login);
        Button registerButton = findViewById(R.id.register);
        usernameInput = findViewById(R.id.username);
        passwordInput = findViewById(R.id.password);

        // Logic for the login button click
        loginButton.setOnClickListener(v -> {
            String user = usernameInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();

            // Validate that inputs are not empty
            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_credentials, Toast.LENGTH_SHORT).show();
                return;
            }

            // Verify credentials against the local SQLite database
            if (dbHelper.checkUser(user, pass)) {
                // Successfully authenticated - Retrieve user details for session persistence
                Cursor userData = dbHelper.getUserData(user);
                if (userData != null && userData.moveToFirst()) {
                    String dbUsername = userData.getString(userData.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                    String role = userData.getString(userData.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ROLE));
                    int canDelete = userData.getInt(userData.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CAN_DELETE));
                    
                    // Save user info to SharedPreferences
                    saveUserSession(dbUsername, role, canDelete);
                    userData.close();
                }
                // Transition to the main dashboard
                navigateToMain();
            } else {
                // Authentication failed
                Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
            }
        });

        // Redirect to the account creation screen
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    // Helper method to store active user data in the app's private preferences.
    private void saveUserSession(String username, String role, int canDelete) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("current_user", username);
        editor.putString("user_role", role);
        editor.putBoolean("can_delete", canDelete == 1);
        editor.apply();
    }

    // Navigates the user to the inventory dashboard activity.
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}
