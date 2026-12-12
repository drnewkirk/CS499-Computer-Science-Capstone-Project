/*
 * SearchItemActivity.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 12, 2026
 * Version: 1.1
 *
 * Description: Provides inventory searching, sorting,
 * and navigation to individual item details.
 */

package com.example.warehouseinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.warehouseinventory.data.InventoryRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Provides inventory searching, sorting, and navigation
 * to the item detail screen.
 */
public class SearchItemActivity extends AppCompatActivity
        implements InventoryAdapter.OnItemClickListener {

    private InventoryAdapter adapter;
    private InventoryRepository inventoryRepository;
    private SearchView searchView;

    // Retains the complete inventory while the displayed list is filtered.
    private List<InventoryItem> allInventory = new ArrayList<>();

    // Reusable index for searching the currently loaded inventory.
    private InventorySearchIndex inventorySearchIndex;

    // Tracks the currently selected sort column and direction.
    private boolean sortByDate = false;
    private boolean ascending = true;

    // Clickable column headers.
    private TextView headerItemName;
    private TextView headerDate;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_item);

        inventoryRepository = new InventoryRepository();

        // Configure the toolbar.
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable navigation back to the dashboard.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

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

        // Initialize the inventory list.
        recyclerView = findViewById(R.id.inventoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new InventoryAdapter(this);
        recyclerView.setAdapter(adapter);

        // Initialize sortable column headers.
        headerItemName = findViewById(R.id.headerItemName);
        headerDate = findViewById(R.id.headerDate);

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

        // Configure sorting by item name.
        headerItemName.setOnClickListener(v -> {
            if (!sortByDate) {
                ascending = !ascending;
            } else {
                sortByDate = false;
                ascending = true;
            }

            filterInventory(searchView.getQuery().toString(), true);
        });

        // Configure sorting by date.
        headerDate.setOnClickListener(v -> {
            if (sortByDate) {
                ascending = !ascending;
            } else {
                sortByDate = true;
                ascending = false;
            }

            filterInventory(searchView.getQuery().toString(), true);
        });

        updateSortHeaders();
    }

    // Updates the column headers to indicate the current sort direction.
    private void updateSortHeaders() {
        String arrow = ascending ? " ▲" : " ▼";

        headerItemName.setText(
                getString(R.string.header_item_name)
                        + (!sortByDate ? arrow : "")
        );

        headerDate.setText(
                getString(R.string.header_date)
                        + (sortByDate ? arrow : "")
        );
    }

    /**
     * Filters and sorts inventory using the existing search index.
     * The original inventory list remains unchanged.
     */

    private void filterInventory(String query) {
        filterInventory(query, false);
    }
    private void filterInventory(String query, boolean scrollToTop) {

        // Build an index if inventory has not loaded yet.
        if (inventorySearchIndex == null) {
            inventorySearchIndex = new InventorySearchIndex(allInventory);
        }

        // Copy the search results before sorting.
        List<InventoryItem> filteredItems =
                new ArrayList<>(inventorySearchIndex.search(query));

        // Select the appropriate comparison method.
        Comparator<String> order = sortByDate
                ? Comparator.naturalOrder()
                : String.CASE_INSENSITIVE_ORDER;

        // Reverse the comparison for descending order.
        if (!ascending) {
            order = order.reversed();
        }

        // Compare items using the selected column.
        Comparator<InventoryItem> comparator = Comparator.comparing(
                sortByDate ? InventoryItem::getDate : InventoryItem::getName,
                Comparator.nullsLast(order)
        );

        // Sort the results, using item ID to resolve ties.
        filteredItems.sort(
                comparator.thenComparingInt(InventoryItem::getId)
        );

        // Return to the top after sorting is complete.
        adapter.submitList(filteredItems, () -> {
            if (scrollToTop) {
                recyclerView.scrollToPosition(0);
            }
        });

        updateSortHeaders();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh inventory whenever the search activity becomes active.
        loadInventoryData();
    }

    // Retrieves inventory records from the API.
    private void loadInventoryData() {
        inventoryRepository.getAllItems(
                new InventoryRepository.InventoryCallback<>() {

                    @Override
                    public void onSuccess(List<InventoryItem> inventoryList) {

                        // Keep a separate copy of the inventory.
                        allInventory = inventoryList == null
                                ? new ArrayList<>()
                                : new ArrayList<>(inventoryList);

                        // Rebuild the index whenever fresh inventory arrives.
                        inventorySearchIndex = new InventorySearchIndex(allInventory);

                        // Preserve the current search query and sort order.
                        String currentQuery = searchView.getQuery().toString();
                        filterInventory(currentQuery);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    SearchItemActivity.this,
                                    "Unable to load inventory: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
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
}