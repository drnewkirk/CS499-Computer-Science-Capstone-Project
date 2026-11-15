package com.example.warehouseinventory;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

// Admin Panel activity that allows users with administrative privileges to manage other users.
// Features include viewing all users, resetting user PINs, and promoting/demoting user roles.
public class AdminActivity extends AppCompatActivity implements UserAdapter.OnUserActionListener {

    private DatabaseHelper dbHelper;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable modern edge-to-edge layout
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize database helper for user data retrieval
        dbHelper = new DatabaseHelper(this);

        // Configure the Toolbar and enable back navigation
        Toolbar toolbar = findViewById(R.id.adminToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust AppBarLayout padding to avoid overlap with the status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.adminAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Setup RecyclerView with the UserAdapter to display the list of users
        RecyclerView recyclerView = findViewById(R.id.userRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(this);
        recyclerView.setAdapter(adapter);

        // Initial load of user data from the database
        loadUserData();
    }

    // Queries all users from the database and updates the RecyclerView adapter.
    private void loadUserData() {
        List<UserInfo> userList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllUsers();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Map database columns to the UserInfo model
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                String first = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIRST_NAME));
                String last = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_NAME));
                String role = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ROLE));
                int canDelete = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CAN_DELETE));
                userList.add(new UserInfo(id, username, first, last, role, canDelete));
            } while (cursor.moveToNext());
            cursor.close();
        }
        // Submit the populated list to the adapter for display
        adapter.submitList(userList);
    }

    // Callback triggered from UserAdapter when the "Reset Password" action is selected.
    // Displays a dialog to enter a new 4-digit PIN for the selected user.
    @Override
    public void onResetPassword(UserInfo user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.prompt_reset_password_title, user.getUsername()));
        
        // Dynamically create an input field for the PIN
        final EditText input = new EditText(this);
        input.setHint(R.string.prompt_new_password);
        // Force numeric keyboard and masked password display
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        // Constraint: PIN must be exactly 4 digits
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});

        builder.setView(input);
        builder.setPositiveButton(R.string.action_save, (dialog, which) -> {
            String newPass = input.getText().toString().trim();
            if (newPass.length() == 4) {
                // Update password in the database
                if (dbHelper.resetUserPassword(user.getId(), newPass)) {
                    Toast.makeText(this, R.string.msg_password_reset, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to reset PIN", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(R.string.action_cancel, null);
        builder.show();
    }

    // Callback triggered from UserAdapter when the "Edit Role" action is selected.
    // Displays a selection list of available roles (Standard, Manager, Admin).
    @Override
    public void onEditRole(UserInfo user) {
        // Human-readable role names from string resources
        String[] options = {
            getString(R.string.role_standard),
            getString(R.string.role_manager),
            getString(R.string.role_admin)
        };
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.prompt_edit_role_title, user.getUsername()));
        builder.setItems(options, (dialog, which) -> {
            String newRole = "user";
            int newCanDelete = 0;
            
            if (which == 1) {
                // Promotion to manager: grants report access and delete permissions
                newRole = "manager";
                newCanDelete = 1;
            } else if (which == 2) {
                // Promotion to administrator: full access
                newRole = "admin";
                newCanDelete = 1;
            }

            // Critical Safeguard: Prevent removing the very last administrator account
            if ("admin".equals(user.getRole()) && !"admin".equals(newRole)) {
                if (dbHelper.getAdminCount() <= 1) {
                    Toast.makeText(this, R.string.error_last_admin, Toast.LENGTH_LONG).show();
                    return;
                }
            }
            
            // Apply the changes to the database
            if (dbHelper.updateUserRoleAndPermission(user.getId(), newRole, newCanDelete)) {
                // Ensure system integrity by checking admin existence
                dbHelper.ensureAdminExists();
                
                // Sync Session: If the admin edited their own account, update their current session preferences
                SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                if (user.getUsername().equals(prefs.getString("current_user", ""))) {
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("user_role", newRole);
                    editor.putBoolean("can_delete", newCanDelete == 1);
                    editor.apply();
                }

                // Refresh the UI to reflect the changes
                loadUserData();
                Toast.makeText(this, getString(R.string.msg_role_updated, newRole), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to update role", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    // Handles back navigation via the Toolbar Up button.
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
