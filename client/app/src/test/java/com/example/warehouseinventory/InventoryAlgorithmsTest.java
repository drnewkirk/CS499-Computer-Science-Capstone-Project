/*
 * InventoryAlgorithmsTest.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 20, 2026
 * Version: 1.0
 * I fell like test names are obvious enough to forego comments
 */

package com.example.warehouseinventory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class InventoryAlgorithmsTest {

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
    public void searchFindsExactItemName() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(
                        createTestInventory(), "Barcode Scanner");

        assertEquals(1, results.size());
        assertEquals("Barcode Scanner", results.get(0).getName());
    }

    @Test
    public void searchFindsPartialItemName() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(
                        createTestInventory(), "Shipping");

        assertEquals(2, results.size());
        assertEquals("Shipping Tape", results.get(0).getName());
        assertEquals("Label Printer", results.get(1).getName());
    }

    @Test
    public void searchIgnoresCapitalization() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(
                        createTestInventory(), "barcode scanner");

        assertEquals(1, results.size());
    }

    @Test
    public void searchFindsDescriptionMatches() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(
                        createTestInventory(), "handheld");

        assertEquals(1, results.size());
        assertEquals("Barcode Scanner", results.get(0).getName());
    }

    @Test
    public void emptySearchReturnsAllItems() {
        List<InventoryItem> inventory = createTestInventory();

        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(inventory, "");

        assertEquals(inventory.size(), results.size());
    }

    @Test
    public void searchWithoutMatchesReturnsEmptyList() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(
                        createTestInventory(), "Forklift");

        assertTrue(results.isEmpty());
    }

    @Test
    public void searchHandlesNullInventory() {
        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(null, "Scanner");

        assertTrue(results.isEmpty());
    }

    @Test
    public void searchSkipsNullInventoryEntries() {
        List<InventoryItem> inventory = createTestInventory();
        inventory.add(null);

        List<InventoryItem> results =
                InventoryAlgorithms.searchInventory(inventory, "Scanner");

        assertEquals(1, results.size());
    }
}
