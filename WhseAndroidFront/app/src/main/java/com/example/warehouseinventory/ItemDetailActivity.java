package com.example.warehouseinventory;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;

// Activity that displays comprehensive details for a selected inventory item.
// Allows users to adjust stock levels, delete the item (if permitted), and view recent activity logs.
public class ItemDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int itemId;
    private String itemName, itemDate, itemDesc;
    private int itemQty;
    
    private TextView qtyText;
    private boolean canDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge system UI layout
        EdgeToEdge.enable(this);
        
        // Setup cutout mode for modern display support
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        // Initialize database access
        dbHelper = new DatabaseHelper(this);

        // Toolbar setup with back navigation
        Toolbar toolbar = findViewById(R.id.detailToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust layout padding to account for the status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Extract item data passed through the Intent
        itemId = getIntent().getIntExtra("item_id", -1);
        itemName = getIntent().getStringExtra("item_name");
        itemQty = getIntent().getIntExtra("item_qty", 0);
        itemDate = getIntent().getStringExtra("item_date");
        itemDesc = getIntent().getStringExtra("item_desc");
        canDelete = getIntent().getBooleanExtra("can_delete", false);

        // Initialize UI component references
        TextView nameText = findViewById(R.id.detailName);
        TextView dateText = findViewById(R.id.detailDate);
        TextView descText = findViewById(R.id.detailDescription);
        qtyText = findViewById(R.id.detailQuantityText);
        View decBtn = findViewById(R.id.decreaseDetailBtn);
        View incBtn = findViewById(R.id.increaseDetailBtn);
        Button deleteBtn = findViewById(R.id.deleteDetailBtn);

        // Set initial UI values
        nameText.setText(itemName);
        dateText.setText(getString(R.string.label_added, itemDate));
        descText.setText(itemDesc != null && !itemDesc.isEmpty() ? itemDesc : getString(R.string.no_description));
        qtyText.setText(String.valueOf(itemQty));

        // Setup quantity adjustment listeners
        decBtn.setOnClickListener(v -> {
            if (itemQty > 0) {
                updateQty(itemQty - 1);
            }
        });

        incBtn.setOnClickListener(v -> updateQty(itemQty + 1));

        // Allow users to tap the quantity text to enter a specific number
        qtyText.setOnClickListener(v -> showCustomQtyDialog());

        // Display delete button only if the user has appropriate permissions
        if (canDelete) {
            deleteBtn.setVisibility(View.VISIBLE);
            deleteBtn.setOnClickListener(v -> showDeleteConfirmation());
        }

        // Display the most recent audit log entry for this item
        updateLastActivity();
    }

    // Queries the database for the last log entry associated with this item and updates the UI.
    private void updateLastActivity() {
        TextView lastActivityText = findViewById(R.id.lastActivityText);
        android.database.Cursor cursor = dbHelper.getLastLogForItem(itemName);
        if (cursor != null && cursor.moveToFirst()) {
            String event = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_EVENT));
            String user = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_USER));
            String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_TIME));
            
            // Format timestamp for readability
            String time = timestamp;
            if (timestamp.length() >= 19) {
                time = timestamp.substring(11);
            }
            
            lastActivityText.setText(getString(R.string.label_last_activity, event, user, time));
            cursor.close();
        } else {
            lastActivityText.setText(R.string.no_recent_activity);
        }
    }

    // Updates the item quantity in both the UI and the database, and creates a log entry.
    private void updateQty(int newQty) {
        if (dbHelper.updateItem(itemId, itemName, newQty, itemDate, itemDesc)) {
            itemQty = newQty;
            qtyText.setText(String.valueOf(itemQty));
            
            // Record the adjustment event in the audit logs
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String user = prefs.getString("current_user", "unknown");
            dbHelper.addLog(itemName, "ADJUSTED", itemQty, user);

            // Check if quantity is low enough to trigger an SMS alert
            if (itemQty < 5) {
                checkAndSendSmsAlert(itemName, itemQty);
            }

            // Refresh activity text to reflect the log entry just created
            updateLastActivity();
        }
    }

    // Displays a dialog allowing the user to type in a specific stock quantity.
    private void showCustomQtyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.prompt_enter_quantity);
        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(itemQty));
        builder.setView(input);
        builder.setPositiveButton(R.string.action_save, (dialog, which) -> {
            String val = input.getText().toString();
            if (!val.isEmpty()) {
                updateQty(Integer.parseInt(val));
            }
        });
        builder.setNegativeButton(R.string.action_cancel, null);
        builder.show();
    }

    // Displays a confirmation dialog before deleting an item from the inventory.
    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_title)
                .setMessage(R.string.confirm_delete_item_msg)
                .setPositiveButton(R.string.action_yes, (dialog, which) -> {
                    // Remove item from database
                    if (dbHelper.deleteItem(itemId)) {
                        // Log the deletion event
                        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                        String user = prefs.getString("current_user", "unknown");
                        dbHelper.addLog(itemName, "DELETED", itemQty, user);

                        Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
                        // Close activity and return to list view
                        finish();
                    }
                })
                .setNegativeButton(R.string.action_no, null)
                .show();
    }

    // Checks for SMS permissions and settings, then sends an automated alert if inventory is low.
    private void checkAndSendSmsAlert(String name, int qty) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean enabled = prefs.getBoolean("sms_enabled", false);
        // Citation: https://developer.android.com/training/permissions/requesting
        if (enabled && ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            try {
                // Citation: https://developer.android.com/reference/android/telephony/SmsManager
                SmsManager smsManager = getSystemService(SmsManager.class);
                String msg = getString(R.string.sms_low_stock_msg, name, qty);
                smsManager.sendTextMessage("5551234", null, msg, null, null);
                Toast.makeText(this, R.string.msg_sms_alert_sent, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                // Silently ignore or log failures for SMS transmission
            }
        }
    }

    // Handles Toolbar Up button interaction.
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
