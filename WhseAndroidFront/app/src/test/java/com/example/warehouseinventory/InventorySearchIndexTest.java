
/*
 * InventorySearchIndexTest.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 22, 2026
 * Version: 1.0
 */

package com.example.warehouseinventory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests the indexed search implementation against expected search behavior.
 */
public class InventorySearchIndexTest {

    private List<InventoryItem> createTestInventory() {
        return new ArrayList<>(Arrays.asList(
                new InventoryItem(1, "Barcode Scanner", 12,
                        "2026-11-01", "Wireless handheld scanner"),
                new InventoryItem(2, "Shipping Tape", 45,
                        "2026-11-02", "Heavy duty packing tape"),
                new InventoryItem(3, "Safety Gloves", 8,
                        "2026-11-03", "Protective warehouse gloves"),
                new InventoryItem(4, "Label Printer", 3,
                        "2026-11-04", "Thermal shipping label printer")
        ));
    }

    @Test
    public void searchFindsPartialItemName() {
        InventorySearchIndex index =
                new InventorySearchIndex(createTestInventory());

        List<InventoryItem> results = index.search("Shipping");

        assertEquals(2, results.size());
        assertEquals("Shipping Tape", results.get(0).getName());
        assertEquals("Label Printer", results.get(1).getName());
    }

    @Test
    public void searchFindsDescriptionMatches() {
        InventorySearchIndex index =
                new InventorySearchIndex(createTestInventory());

        List<InventoryItem> results = index.search("handheld");

        assertEquals(1, results.size());
        assertEquals("Barcode Scanner", results.get(0).getName());
    }

    @Test
    public void searchIgnoresCapitalization() {
        InventorySearchIndex index =
                new InventorySearchIndex(createTestInventory());

        List<InventoryItem> results = index.search("barcode scanner");

        assertEquals(1, results.size());
    }

    @Test
    public void emptySearchReturnsAllItems() {
        List<InventoryItem> inventory = createTestInventory();
        InventorySearchIndex index = new InventorySearchIndex(inventory);

        assertEquals(inventory.size(), index.search("").size());
    }

    @Test
    public void searchWithoutMatchesReturnsEmptyList() {
        InventorySearchIndex index =
                new InventorySearchIndex(createTestInventory());

        assertTrue(index.search("Forklift").isEmpty());
    }

    @Test
    public void searchHandlesNullInventory() {
        InventorySearchIndex index = new InventorySearchIndex(null);

        assertTrue(index.search("Scanner").isEmpty());
    }

    @Test
    public void searchSkipsNullEntries() {
        List<InventoryItem> inventory = createTestInventory();
        inventory.add(null);

        InventorySearchIndex index = new InventorySearchIndex(inventory);
        List<InventoryItem> results = index.search("Scanner");

        assertEquals(1, results.size());
    }

    @Test
    public void indexedResultsMatchLinearSearch() {
        List<InventoryItem> inventory = createTestInventory();
        InventorySearchIndex index = new InventorySearchIndex(inventory);

        String[] queries = {
                "Shipping", "handheld", "barcode scanner",
                "Printer", "Forklift", "", null
        };

        for (String query : queries) {
            List<InventoryItem> linearResults =
                    InventoryAlgorithms.searchInventory(inventory, query);

            List<InventoryItem> indexedResults = index.search(query);

            assertEquals(
                    "Results should match for query: " + query,
                    linearResults,
                    indexedResults
            );
        }
    }
}
