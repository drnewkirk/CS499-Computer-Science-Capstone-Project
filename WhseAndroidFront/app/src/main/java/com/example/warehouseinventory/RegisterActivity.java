package com.example.warehouseinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;

// Activity that handles new user registration.
// Supports both standard user creation and initial administrative setup.
public class RegisterActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText usernameInput, firstNameInput, lastNameInput, passwordInput, confirmPasswordInput;
    // Flag to determine if this instance is for creating the primary administrator
    private boolean isSetupAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge support for modern UI rendering
        EdgeToEdge.enable(this);
        
        // Setup cutout mode for modern display support
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize database access
        dbHelper = new DatabaseHelper(this);
        // Determine if we are in admin setup mode based on incoming intent data
        isSetupAdmin = getIntent().getBooleanExtra("setup_admin", false);

        // Configure the Toolbar
        Toolbar toolbar = findViewById(R.id.registerToolbar);
        setSupportActionBar(toolbar);
        
        // Dynamically set title and navigation based on mode
        if (isSetupAdmin) {
            getSupportActionBar().setTitle(R.string.setup_admin_title);
        } else {
            // Only show back button for standard registration
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        // Adjust layout padding to account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Initialize UI components for registration inputs
        usernameInput = findViewById(R.id.username);
        firstNameInput = findViewById(R.id.firstName);
        lastNameInput = findViewById(R.id.lastName);
        passwordInput = findViewById(R.id.password);
        confirmPasswordInput = findViewById(R.id.confirmPassword);
        Button registerButton = findViewById(R.id.registerButton);

        // Update button text for admin setup mode
        if (isSetupAdmin) {
            registerButton.setText(R.string.action_create_admin_account);
        }

        // Setup click listener for the registration submission
        registerButton.setOnClickListener(v -> {
            handleRegistration();
        });
    }

    // Logic to validate user inputs and persist the new account to the database.
    private void handleRegistration() {
        String username = usernameInput.getText().toString().trim();
        String firstName = firstNameInput.getText().toString().trim();
        String lastName = lastNameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Basic validation: ensure no fields are empty
        if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, R.string.error_fields_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation: Ensure PINs match
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_passwords_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation: Ensure PIN is exactly 4 digits
        if (password.length() != 4) {
            Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        // Database check: prevent duplicate usernames
        if (dbHelper.isUserExists(username)) {
            Toast.makeText(this, R.string.error_user_exists, Toast.LENGTH_SHORT).show();
            return;
        }

        // Assign roles and permissions based on registration mode
        String role = isSetupAdmin ? "admin" : "user";
        int canDelete = isSetupAdmin ? 1 : 0;

        // Attempt to persist the new user to SQLite
        if (dbHelper.addUser(username, firstName, lastName, password, role, canDelete)) {
            Toast.makeText(this, isSetupAdmin ? R.string.msg_admin_created : R.string.msg_account_created, Toast.LENGTH_SHORT).show();
            // Automatically log the user in after registration
            saveUserSession(username, role, canDelete);
            navigateToMain();
        } else {
            Toast.makeText(this, R.string.error_registration_failed, Toast.LENGTH_SHORT).show();
        }
    }

    // Stores the newly created user's session data in private preferences.
    private void saveUserSession(String username, String role, int canDelete) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("current_user", username);
        editor.putString("user_role", role);
        editor.putBoolean("can_delete", canDelete == 1);
        editor.apply();
    }

    // Transitions the user to the main dashboard and clears the current activity from the stack.
    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    // Handles Toolbar Up navigation, preventing back-navigation during initial admin setup.
    @Override
    public boolean onSupportNavigateUp() {
        if (!isSetupAdmin) {
            getOnBackPressedDispatcher().onBackPressed();
        }
        return true;
    }
}
