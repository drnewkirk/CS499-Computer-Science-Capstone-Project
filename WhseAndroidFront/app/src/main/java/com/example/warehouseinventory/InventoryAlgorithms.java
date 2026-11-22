
/*
 * InventoryAlgorithms.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 18, 2026
 * Version: 1.0
 */

package com.example.warehouseinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contains reusable algorithms for searching inventory records.
 */
public class InventoryAlgorithms {

    private InventoryAlgorithms() {
        // Utility class; instances are not needed.
    }

    /**
     * Searches inventory items by name or description.
     *
     * @param inventory The inventory records to search.
     * @param query The text to search for.
     * @return A list of matching inventory items.
     */
    public static List<InventoryItem> searchInventory(
            List<InventoryItem> inventory,
            String query) {

        List<InventoryItem> results = new ArrayList<>();

        if (inventory == null) {
            return results;
        }

        // An empty search returns the full inventory.
        if (query == null || query.trim().isEmpty()) {
            results.addAll(inventory);
            return results;
        }

        String searchTerm = query.trim().toLowerCase(Locale.ROOT);

        // Check each item for a match in its name or description.
        for (InventoryItem item : inventory) {

            if (item == null) {
                continue;
            }

            String name = item.getName() == null
                    ? ""
                    : item.getName().toLowerCase(Locale.ROOT);

            String description = item.getDescription() == null
                    ? ""
                    : item.getDescription().toLowerCase(Locale.ROOT);

            if (name.contains(searchTerm)
                    || description.contains(searchTerm)) {
                results.add(item);
            }
        }

        return results;
    }
}
