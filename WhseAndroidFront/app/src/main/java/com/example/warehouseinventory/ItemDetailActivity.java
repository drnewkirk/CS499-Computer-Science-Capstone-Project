
package com.example.warehouseinventory;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.view.WindowManager;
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

import com.example.warehouseinventory.data.InventoryRepository;

// Activity that displays comprehensive details for a selected inventory item.
// Allows users to adjust stock levels, delete the item (if permitted), and view recent activity logs.
public class ItemDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private InventoryRepository inventoryRepository;

    private int itemId;
    private String itemName, itemDate, itemDesc;
    private int itemQty;

    private TextView qtyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge system UI layout
        EdgeToEdge.enable(this);

        // Setup cutout mode for modern display support
        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        // Initialize database helper for local audit logging
        dbHelper = new DatabaseHelper(this);

        // Initialize repository for communicating with the inventory API
        inventoryRepository = new InventoryRepository();

        // Toolbar setup with back navigation
        Toolbar toolbar = findViewById(R.id.detailToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust layout padding to account for the status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() |
                            WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Extract item data passed through the Intent
        itemId = getIntent().getIntExtra("item_id", -1);
        itemName = getIntent().getStringExtra("item_name");
        itemQty = getIntent().getIntExtra("item_qty", 0);
        itemDate = getIntent().getStringExtra("item_date");
        itemDesc = getIntent().getStringExtra("item_desc");
        boolean canDelete = getIntent().getBooleanExtra("can_delete", false);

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
        descText.setText(
                itemDesc != null && !itemDesc.isEmpty()
                        ? itemDesc
                        : getString(R.string.no_description)
        );
        qtyText.setText(String.valueOf(itemQty));

        // Setup quantity adjustment listeners
        // Setup quantity adjustment listeners
        decBtn.setOnClickListener(v -> adjustQty(-1));

        incBtn.setOnClickListener(v -> adjustQty(1));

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

    // Retrieves the last log entry for this item from the local audit database
    private void updateLastActivity() {
        TextView lastActivityText = findViewById(R.id.lastActivityText);

        android.database.Cursor cursor = dbHelper.getLastLogForItem(itemName);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String event = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_EVENT)
                );

                String user = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_USER)
                );

                String timestamp = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_TIME)
                );

                // Format timestamp for readability
                String time = timestamp;
                if (timestamp.length() >= 19) {
                    time = timestamp.substring(11);
                }

                lastActivityText.setText(
                        getString(R.string.label_last_activity, event, user, time)
                );
            } else {
                lastActivityText.setText(R.string.no_recent_activity);
            }

            cursor.close();
        } else {
            lastActivityText.setText(R.string.no_recent_activity);
        }
    }


    // Adjusts inventory quantity through the atomic API endpoint.
    private void adjustQty(int adjustment) {

        inventoryRepository.adjustQuantity(
                itemId,
                adjustment,
                new InventoryRepository.InventoryCallback<>() {

                    @Override
                    public void onSuccess(InventoryItem result) {
                        itemQty = result.getQuantity();
                        qtyText.setText(String.valueOf(itemQty));

                        SharedPreferences prefs = getSharedPreferences(
                                "app_prefs",
                                MODE_PRIVATE
                        );

                        String user = prefs.getString("current_user", "unknown");

                        // Record the adjustment in the local audit log.
                        dbHelper.addLog(
                                itemName,
                                "ADJUSTED",
                                itemQty,
                                user
                        );

                        if (itemQty < 5) {
                            checkAndSendSmsAlert(itemName, itemQty);
                        }

                        updateLastActivity();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                ItemDetailActivity.this,
                                "Unable to update quantity: " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // Updates the item quantity through the API and records the change
    private void updateQty(int newQty) {

        // Make sure the quantity is not negative
        if (newQty < 0) {
            Toast.makeText(
                    this,
                    "Quantity cannot be negative.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Create an updated item using the existing item information
        InventoryItem updatedItem = new InventoryItem(
                itemId,
                itemName,
                newQty,
                itemDate,
                itemDesc
        );

        // Send the updated item to the API
        inventoryRepository.updateItem(
                itemId,
                updatedItem,
                new InventoryRepository.InventoryCallback<>() {

                    @Override
                    public void onSuccess(InventoryItem result) {

                        // Update the displayed quantity after the server confirms the change
                        itemQty = result.getQuantity();
                        qtyText.setText(String.valueOf(itemQty));

                        // Record the adjustment event in the local audit logs
                        SharedPreferences prefs = getSharedPreferences(
                                "app_prefs",
                                MODE_PRIVATE
                        );

                        String user = prefs.getString("current_user", "unknown");

                        dbHelper.addLog(
                                itemName,
                                "ADJUSTED",
                                itemQty,
                                user
                        );

                        // Check if quantity is low enough to trigger an SMS alert
                        if (itemQty < 5) {
                            checkAndSendSmsAlert(itemName, itemQty);
                        }

                        // Refresh activity text to reflect the log entry just created
                        updateLastActivity();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                ItemDetailActivity.this,
                                "Unable to update quantity: " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // Displays a dialog allowing the user to type in a specific stock quantity
    private void showCustomQtyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.prompt_enter_quantity);

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(itemQty));

        builder.setView(input);

        builder.setPositiveButton(R.string.action_save, (dialog, which) -> {
            String val = input.getText().toString().trim();

            if (!val.isEmpty()) {
                try {
                    int newQty = Integer.parseInt(val);
                    updateQty(newQty);
                } catch (NumberFormatException e) {
                    Toast.makeText(
                            this,
                            "Please enter a valid quantity.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });

        builder.setNegativeButton(R.string.action_cancel, null);
        builder.show();
    }

    // Displays a confirmation dialog before deleting an item from the inventory
    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_title)
                .setMessage(R.string.confirm_delete_item_msg)
                .setPositiveButton(R.string.action_yes, (dialog, which) -> {

                    // Send delete request to the API
                    inventoryRepository.deleteItem(
                            itemId,
                            new InventoryRepository.InventoryCallback<>() {

                                @Override
                                public void onSuccess(Void result) {

                                    // Log the deletion event after the API confirms success
                                    SharedPreferences prefs = getSharedPreferences(
                                            "app_prefs",
                                            MODE_PRIVATE
                                    );

                                    String user = prefs.getString(
                                            "current_user",
                                            "unknown"
                                    );

                                    dbHelper.addLog(
                                            itemName,
                                            "DELETED",
                                            itemQty,
                                            user
                                    );

                                    Toast.makeText(
                                            ItemDetailActivity.this,
                                            R.string.msg_item_deleted,
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    // Close activity and return to the inventory list
                                    finish();
                                }

                                @Override
                                public void onError(String message) {
                                    Toast.makeText(
                                            ItemDetailActivity.this,
                                            "Unable to delete item: " + message,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .setNegativeButton(R.string.action_no, null)
                .show();
    }

    // Checks for SMS permissions and settings, then sends an automated alert if inventory is low
    private void checkAndSendSmsAlert(String name, int qty) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean enabled = prefs.getBoolean("sms_enabled", false);

        if (enabled && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED) {

            try {
                SmsManager smsManager = getSystemService(SmsManager.class);
                String msg = getString(R.string.sms_low_stock_msg, name, qty);

                smsManager.sendTextMessage("5551234", null, msg, null, null);

                Toast.makeText(
                        this,
                        R.string.msg_sms_alert_sent,
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                // Ignore SMS transmission failures
            }
        }
    }

    // Handles Toolbar Up button interaction
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
