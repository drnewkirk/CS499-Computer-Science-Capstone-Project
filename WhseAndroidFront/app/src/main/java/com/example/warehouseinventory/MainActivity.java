
package com.example.warehouseinventory;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
//importing newly created repo that handles db requests
import com.example.warehouseinventory.data.InventoryRepository;

import java.util.List;

// Main dashboard activity that displays the inventory list and provides navigation to other app features.
// Implements InventoryAdapter.OnItemClickListener to handle interactions within the list.
public class MainActivity extends AppCompatActivity implements InventoryAdapter.OnItemClickListener {

    private DatabaseHelper dbHelper;
    private InventoryAdapter adapter;
    private InventoryRepository inventoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge support for modern UI rendering
        EdgeToEdge.enable(this);

        // Ensure content avoids being obscured by display cutouts (notches)
        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database helper for local audit logging
        dbHelper = new DatabaseHelper(this);

        // Initialize repository for communicating with the inventory API
        inventoryRepository = new InventoryRepository();

        // Setup the Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Adjust layout padding to account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainAppBarLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() |
                            WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        // Retrieve user permissions for delete functionality
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean canDelete = prefs.getBoolean("can_delete", false);

        // Setup the RecyclerView for inventory display
        RecyclerView recyclerView = findViewById(R.id.inventoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter with delete permission status
        adapter = new InventoryAdapter(canDelete, this);
        recyclerView.setAdapter(adapter);

        // TODO: Add a SearchView for filtering inventory items.
        // TODO: Add sorting options (alphabetical, quantity, date).

        // Setup FloatingActionButton for adding new items
        findViewById(R.id.addItemButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddItemActivity.class);
            startActivity(intent);
        });
    }

    // Inflates the options menu for the dashboard
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // Adjusts menu visibility based on user roles (Admin/Manager/Standard User)
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "user");

        MenuItem reportsItem = menu.findItem(R.id.action_reports);
        if (reportsItem != null) {
            // Only non-standard users can view reports
            reportsItem.setVisible(!"user".equals(role));
        }

        MenuItem adminItem = menu.findItem(R.id.action_admin);
        if (adminItem != null) {
            // Only admins can view user management
            adminItem.setVisible("admin".equals(role));
        }

        return super.onPrepareOptionsMenu(menu);
    }

    // Handles selection of items from the options menu
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_sms_settings) {
            startActivity(new Intent(this, SmsSettingsActivity.class));
            return true;
        } else if (id == R.id.action_reports) {
            startActivity(new Intent(this, ReportsMenuActivity.class));
            return true;
        } else if (id == R.id.action_admin) {
            startActivity(new Intent(this, AdminActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Clears the user session and returns to the login screen
    private void logout() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);

        // Clear task stack to prevent going back to dashboard after logout
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh inventory data whenever the activity becomes active
        loadInventoryData();
    }

    // Retrieves inventory from the API and updates the list adapter
    private void loadInventoryData() {
        inventoryRepository.getAllItems(
                new InventoryRepository.InventoryCallback<List<InventoryItem>>() {

                    @Override
                    public void onSuccess(List<InventoryItem> inventoryList) {
                        adapter.submitList(inventoryList);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Unable to load inventory: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    // Callback for delete button click in the list
    @Override
    public void onDeleteClick(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        // Display a confirmation dialog before deletion
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_msg, item.getName()))
                .setPositiveButton(R.string.action_yes, (dialog, which) -> {

                    // Send delete request to the API
                    inventoryRepository.deleteItem(
                            item.getId(),
                            new InventoryRepository.InventoryCallback<Void>() {

                                @Override
                                public void onSuccess(Void result) {

                                    // Log the deletion after the API confirms success
                                    SharedPreferences prefs = getSharedPreferences(
                                            "app_prefs",
                                            MODE_PRIVATE
                                    );

                                    String user = prefs.getString(
                                            "current_user",
                                            "unknown"
                                    );

                                    dbHelper.addLog(
                                            item.getName(),
                                            "DELETED",
                                            item.getQuantity(),
                                            user
                                    );

                                    // Refresh inventory from the API
                                    loadInventoryData();

                                    Toast.makeText(
                                            MainActivity.this,
                                            R.string.msg_item_deleted,
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                                @Override
                                public void onError(String message) {
                                    Toast.makeText(
                                            MainActivity.this,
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
    // Callback for clicking an item to view its details
    @Override
    public void onItemClick(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean canDelete = prefs.getBoolean("can_delete", false);

        // Pass item data to the detail activity
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra("item_id", item.getId());
        intent.putExtra("item_name", item.getName());
        intent.putExtra("item_qty", item.getQuantity());
        intent.putExtra("item_date", item.getDate());
        intent.putExtra("item_desc", item.getDescription());
        intent.putExtra("can_delete", canDelete);

        startActivity(intent);
    }

    // Callback to increment item quantity
    @Override
    public void onIncreaseQty(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);
        int newQty = item.getQuantity() + 1;

        updateItemQty(item, newQty);
    }

    // Callback to decrement item quantity
    @Override
    public void onDecreaseQty(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        if (item.getQuantity() > 0) {
            int newQty = item.getQuantity() - 1;
            updateItemQty(item, newQty);
        }
    }

    // Updates item quantity through the API and records the change
    private void updateItemQty(InventoryItem item, int newQty) {

        // Create an updated item using the existing item information
        InventoryItem updatedItem = new InventoryItem(
                item.getId(),
                item.getName(),
                newQty,
                item.getDate(),
                item.getDescription()
        );

        // Send the updated item to the API
        inventoryRepository.updateItem(
                item.getId(),
                updatedItem,
                new InventoryRepository.InventoryCallback<InventoryItem>() {

                    @Override
                    public void onSuccess(InventoryItem result) {

                        // Record the quantity change in the local audit log
                        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                        String user = prefs.getString("current_user", "unknown");

                        dbHelper.addLog(
                                item.getName(),
                                "ADJUSTED",
                                newQty,
                                user
                        );

                        // Trigger SMS alert if below threshold
                        if (newQty < 5) {
                            checkAndSendSmsAlert(item.getName(), newQty);
                        }

                        // Refresh inventory using the updated data from the API
                        loadInventoryData();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                MainActivity.this,
                                "Unable to update quantity: " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // Performs checks for SMS permission and sends alert if enabled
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

                // TODO: Adjust when custom number functionality implemented
                smsManager.sendTextMessage("5551234", null, msg, null, null);

                Toast.makeText(
                        this,
                        R.string.msg_sms_alert_sent,
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                // Ignore failures
            }
        }
    }
}
