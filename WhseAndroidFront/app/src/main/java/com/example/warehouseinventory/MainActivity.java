/*
 * MainActivity.java
 * Danny Newkirk
 * SNHU CS-499
 * Latest Revision: November 22, 2026
 * Version: 2.5
 */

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
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.warehouseinventory.data.InventoryRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Main dashboard for viewing and managing warehouse inventory.
 * Handles inventory searching, navigation, and item operations.
 */
public class MainActivity extends AppCompatActivity
        implements InventoryAdapter.OnItemClickListener {

    private DatabaseHelper dbHelper;
    private InventoryAdapter adapter;
    private InventoryRepository inventoryRepository;
    private SearchView searchView;

    // Retains the complete inventory while the displayed list is filtered.
    private List<InventoryItem> allInventory = new ArrayList<>();

    // Reusable index for searching the currently loaded inventory.
    private InventorySearchIndex inventorySearchIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        inventoryRepository = new InventoryRepository();

        // Configure the toolbar.
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Adjust layout padding for system bars and display cutouts.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainAppBarLayout),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );
                    v.setPadding(0, systemBars.top, 0, 0);
                    return insets;
                }
        );

        // Retrieve the user's permissions.
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean canDelete = prefs.getBoolean("can_delete", false);

        // Initialize the inventory list.
        RecyclerView recyclerView = findViewById(R.id.inventoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new InventoryAdapter(canDelete, this);
        recyclerView.setAdapter(adapter);

        // Configure inventory searching.
        searchView = findViewById(R.id.inventorySearchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterInventory(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterInventory(newText);
                return true;
            }
        });

        // Open the screen for adding inventory items.
        findViewById(R.id.addItemButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddItemActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Filters the inventory using the search algorithm.
     * The original inventory list remains unchanged.
     */
    private void filterInventory(String query) {
        // Build an index if inventory has not loaded yet.
        if (inventorySearchIndex == null) {
            inventorySearchIndex = new InventorySearchIndex(allInventory);
        }

        List<InventoryItem> filteredItems =
                inventorySearchIndex.search(query);

        adapter.submitList(filteredItems);
    }

    // Inflates the dashboard options menu.
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // Adjusts menu visibility according to the user's role.
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "user");

        MenuItem reportsItem = menu.findItem(R.id.action_reports);
        if (reportsItem != null) {
            reportsItem.setVisible(!"user".equals(role));
        }

        MenuItem adminItem = menu.findItem(R.id.action_admin);
        if (adminItem != null) {
            adminItem.setVisible("admin".equals(role));
        }

        return super.onPrepareOptionsMenu(menu);
    }

    // Handles selections from the dashboard menu.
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

    // Clears the session and returns the user to the login screen.
    private void logout() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh inventory whenever the dashboard becomes active.
        loadInventoryData();
    }

    // Retrieves inventory records from the API.
    private void loadInventoryData() {
        inventoryRepository.getAllItems(
                new InventoryRepository.InventoryCallback<List<InventoryItem>>() {

                    @Override
                    public void onSuccess(List<InventoryItem> inventoryList) {

                        // Keep a separate copy so searching does not affect the source list.
                        allInventory = inventoryList == null
                                ? new ArrayList<>()
                                : new ArrayList<>(inventoryList);

                        // Rebuild the index whenever fresh inventory arrives from the API.
                        inventorySearchIndex = new InventorySearchIndex(allInventory);

                        String currentQuery = searchView.getQuery().toString();
                        filterInventory(currentQuery);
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

    // Handles deletion requests from the inventory adapter.
    @Override
    public void onDeleteClick(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_msg, item.getName()))
                .setPositiveButton(R.string.action_yes, (dialog, which) -> {

                    inventoryRepository.deleteItem(
                            item.getId(),
                            new InventoryRepository.InventoryCallback<Void>() {

                                @Override
                                public void onSuccess(Void result) {
                                    SharedPreferences prefs =
                                            getSharedPreferences("app_prefs", MODE_PRIVATE);

                                    String user = prefs.getString(
                                            "current_user",
                                            "unknown"
                                    );

                                    // Record the deletion after API confirmation.
                                    dbHelper.addLog(
                                            item.getName(),
                                            "DELETED",
                                            item.getQuantity(),
                                            user
                                    );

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

    // Opens the detail screen for the selected inventory item.
    @Override
    public void onItemClick(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean canDelete = prefs.getBoolean("can_delete", false);

        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra("item_id", item.getId());
        intent.putExtra("item_name", item.getName());
        intent.putExtra("item_qty", item.getQuantity());
        intent.putExtra("item_date", item.getDate());
        intent.putExtra("item_desc", item.getDescription());
        intent.putExtra("can_delete", canDelete);

        startActivity(intent);
    }

    // Increases the selected item's quantity.
    @Override
    public void onIncreaseQty(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);
        updateItemQty(item, item.getQuantity() + 1);
    }

    // Decreases the selected item's quantity when above zero.
    @Override
    public void onDecreaseQty(int position) {
        InventoryItem item = adapter.getCurrentList().get(position);

        if (item.getQuantity() > 0) {
            updateItemQty(item, item.getQuantity() - 1);
        }
    }

    // Updates item quantity through the API and records the change.
    private void updateItemQty(InventoryItem item, int newQty) {

        InventoryItem updatedItem = new InventoryItem(
                item.getId(),
                item.getName(),
                newQty,
                item.getDate(),
                item.getDescription()
        );

        inventoryRepository.updateItem(
                item.getId(),
                updatedItem,
                new InventoryRepository.InventoryCallback<InventoryItem>() {

                    @Override
                    public void onSuccess(InventoryItem result) {
                        SharedPreferences prefs =
                                getSharedPreferences("app_prefs", MODE_PRIVATE);

                        String user = prefs.getString("current_user", "unknown");

                        // Record the quantity adjustment in the local audit log.
                        dbHelper.addLog(
                                item.getName(),
                                "ADJUSTED",
                                newQty,
                                user
                        );

                        if (newQty < 5) {
                            checkAndSendSmsAlert(item.getName(), newQty);
                        }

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

    // Sends a low-stock SMS alert when the feature is enabled and permitted.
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

                // TODO: Remove SMS low-stock notifications in a future revision.
                // This feature is being retired because it no longer aligns
                // with the direction of the updated inventory management system.
                smsManager.sendTextMessage("5551234", null, msg, null, null);

                Toast.makeText(
                        this,
                        R.string.msg_sms_alert_sent,
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                Toast.makeText(
                        this,
                        "Unable to send SMS alert.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}
