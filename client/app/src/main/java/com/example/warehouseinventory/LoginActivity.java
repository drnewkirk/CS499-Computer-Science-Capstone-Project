
/*
 * LoginActivity.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: June 28, 2026
 * Version: 1.0
 *
 * Description: Authenticates users through the backend API, stores
 * JWT session information, and manages access to the inventory screen.
 */

package com.example.warehouseinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.text.InputType;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.warehouseinventory.network.ApiClient;
import com.example.warehouseinventory.network.AuthApiService;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput, passwordInput;
    private Button loginButton, serverSettingsButton;

    private AuthApiService authApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);

        // Initialize the backend authentication service.
        ApiClient.initialize(this);
        authApiService = ApiClient.getAuthService();

        // Restore an existing authenticated session.
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        String token = prefs.getString("auth_token", null);

        if (token != null && !token.isEmpty()) {
            String currentUser = prefs.getString("current_user", "User");

            Toast.makeText(
                    this,
                    getString(R.string.session_restored, currentUser),
                    Toast.LENGTH_SHORT
            ).show();

            navigateToMain();
            return;
        }

        // Load the login screen.
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.loginCoordinator),
                (v, insets) -> {
                    Insets insetsToApply = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    v.setPadding(0, insetsToApply.top, 0, 0);
                    return insets;
                }
        );

        // Initialize UI components.
        loginButton = findViewById(R.id.login);
        usernameInput = findViewById(R.id.username);
        passwordInput = findViewById(R.id.password);


        // Configure the backend server connection.
        serverSettingsButton = findViewById(R.id.serverSettings);
        serverSettingsButton.setOnClickListener(v -> showServerSettings());

        loginButton.setOnClickListener(v -> attemptLogin());
    }

    // Displays the server connection settings.
    private void showServerSettings() {
        EditText serverInput = new EditText(this);

        serverInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_URI);

        serverInput.setSingleLine(true);
        serverInput.setHint(R.string.server_url_hint);
        serverInput.setText(ApiClient.getServerUrl());

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (24 * getResources()
                .getDisplayMetrics().density);

        container.setPadding(padding, 0, padding, 0);
        container.addView(serverInput);

        androidx.appcompat.app.AlertDialog dialog =
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.action_server_settings)
                        .setMessage(R.string.server_settings_message)
                        .setView(container)
                        .setPositiveButton(R.string.action_save, null)
                        .setNegativeButton(R.string.action_cancel, null)
                        .create();

        dialog.show();

        dialog.getButton(
                androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {
            try {
                ApiClient.setServerUrl(
                        serverInput.getText().toString()
                );

                // Refresh the authentication service.
                authApiService = ApiClient.getAuthService();

                passwordInput.setText("");

                Toast.makeText(
                        this,
                        R.string.server_settings_saved,
                        Toast.LENGTH_SHORT
                ).show();

                dialog.dismiss();

            } catch (IllegalArgumentException e) {
                serverInput.setError(e.getMessage());
            }
        });
    }

    // Sends login credentials to the backend API.
    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.error_empty_credentials,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        loginButton.setEnabled(false);
        serverSettingsButton.setEnabled(false);

        AuthApiService.LoginRequest request =
                new AuthApiService.LoginRequest(username, password);

        authApiService.login(request).enqueue(new Callback<>() {

            @Override
            public void onResponse(
                    @NonNull Call<AuthApiService.LoginResponse> call,
                    @NonNull Response<AuthApiService.LoginResponse> response
            ) {
                loginButton.setEnabled(true);
                serverSettingsButton.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthApiService.LoginResponse loginResponse = response.body();

                    if (loginResponse.token == null || loginResponse.user == null) {
                        showLoginError();
                        return;
                    }

                    saveUserSession(
                            loginResponse.token,
                            loginResponse.user.username,
                            loginResponse.user.role
                    );

                    navigateToMain();

                } else {
                    showLoginError();
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<AuthApiService.LoginResponse> call,
                    @NonNull Throwable throwable
            ) {
                loginButton.setEnabled(true);
                serverSettingsButton.setEnabled(true);

                Toast.makeText(
                        LoginActivity.this,
                        "Unable to connect to the server. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    // Stores the authenticated user and JWT token locally.
    private void saveUserSession(String token, String username, String role) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        prefs.edit()
                .clear()
                .putString("auth_token", token)
                .putString("current_user", username)
                .putString("user_role", role)
                .putBoolean("can_delete", false)
                .apply();
    }

    // Displays a generic authentication error.
    private void showLoginError() {
        Toast.makeText(
                this,
                R.string.error_invalid_credentials,
                Toast.LENGTH_SHORT
        ).show();
    }

    // Opens the inventory dashboard.
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
