
/*
 * InventorySearchIndex.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 22, 2026
 * Version: 1.0
 */

package com.example.warehouseinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stores normalized inventory text to reduce repeated string processing
 * during searches.
 *
 * The index supports partial, case-insensitive searches across item names
 * and descriptions. It must be rebuilt when the inventory changes.
 */
public class InventorySearchIndex {

    private final List<InventoryItem> inventory;
    private final List<SearchEntry> entries;

    /**
     * Builds a search index from the supplied inventory records.
     *
     * @param inventory The inventory records to index.
     */
    public InventorySearchIndex(List<InventoryItem> inventory) {
        this.inventory = inventory == null
                ? new ArrayList<>()
                : new ArrayList<>(inventory);

        this.entries = new ArrayList<>();

        // Normalize item text once so searches can reuse it.
        for (InventoryItem item : this.inventory) {
            if (item == null) {
                entries.add(new SearchEntry(null, "", ""));
                continue;
            }

            String name = item.getName() == null
                    ? ""
                    : item.getName().toLowerCase(Locale.ROOT);

            String description = item.getDescription() == null
                    ? ""
                    : item.getDescription().toLowerCase(Locale.ROOT);

            entries.add(new SearchEntry(item, name, description));
        }
    }

    /**
     * Searches indexed inventory by item name or description.
     *
     * @param query The text to search for.
     * @return A list of matching inventory records.
     */
    public List<InventoryItem> search(String query) {
        List<InventoryItem> results = new ArrayList<>();

        // An empty search returns the original inventory records.
        if (query == null || query.trim().isEmpty()) {
            results.addAll(inventory);
            return results;
        }

        String searchTerm = query.trim().toLowerCase(Locale.ROOT);

        // Search the precomputed text without normalizing each record again.
        for (SearchEntry entry : entries) {
            if (entry.item == null) {
                continue;
            }

            if (entry.name.contains(searchTerm)
                    || entry.description.contains(searchTerm)) {
                results.add(entry.item);
            }
        }

        return results;
    }

    /**
     * Holds an inventory record and its normalized searchable text.
     */
    private static class SearchEntry {

        private final InventoryItem item;
        private final String name;
        private final String description;

        private SearchEntry(
                InventoryItem item,
                String name,
                String description) {

            this.item = item;
            this.name = name;
            this.description = description;
        }
    }
}
