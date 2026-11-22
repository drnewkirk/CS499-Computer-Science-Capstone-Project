
/*
 * InventoryAlgorithmsBenchmarkTest.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 22, 2026
 * Version: 1.2
 */

package com.example.warehouseinventory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Custom performance comparison of linear and precomputed indexed searches.
 *
 * This is not a formal industry benchmark suite. It uses JVM warmup,
 * repeated measurements, median execution times, and increasing dataset
 * sizes. JMH provides a more comprehensive benchmarking framework.
 *
 * Dataset creation, index construction, and search execution are measured
 * separately to make the additional cost of indexing visible.
 */
public class InventoryAlgorithmsBenchmarkTest {

    private static final int WARMUP_RUNS = 10;
    private static final int MEASURED_RUNS = 31;

    private static final int BUILD_WARMUP_RUNS = 3;
    private static final int BUILD_MEASURED_RUNS = 7;

    private volatile int resultCount;

    private static final String[] ITEM_NAMES = {
            "Industrial Safety Gloves", "Pallet Jack Wheel",
            "Barcode Scanner", "Thermal Label Roll", "Shipping Tape",
            "Safety Vest", "Packing Slip Envelopes", "Stretch Wrap",
            "Corrugated Shipping Box", "Bubble Wrap Roll", "Utility Knife",
            "Replacement Utility Blades", "Steel Toe Work Boots",
            "Hearing Protection", "Safety Glasses", "Hard Hat",
            "Dock Plate", "Conveyor Belt Roller", "Printer Ribbon",
            "Shipping Label Printer", "Handheld Radio", "Wooden Pallet",
            "Plastic Storage Tote", "Metal Shelving Bracket", "Shelf Bin",
            "Bungee Cord", "Ratchet Strap", "Cargo Net", "Dock Bumper",
            "Floor Marking Tape", "Cleaning Solution", "Absorbent Spill Pads",
            "First Aid Kit", "Fire Extinguisher", "Flashlight",
            "Rechargeable Battery Pack", "USB Charging Cable",
            "Computer Mouse", "USB Keyboard", "Monitor Stand",
            "Ethernet Cable", "Power Strip", "Thermal Printer Cleaning Kit",
            "Scanner Charging Cradle", "Scanner Trigger Handle",
            "Pallet Jack Handle", "Pallet Jack Hydraulic Oil",
            "Conveyor Drive Belt", "Roller Chain", "Machine Lubricant",
            "Replacement Casters"
    };

    private static final String[] VARIANTS = {
            "Single Unit", "2 Pack", "5 Pack", "10 Pack",
            "Bulk Pack", "Standard Size", "Heavy Duty",
            "Compact", "Large", "Replacement"
    };

    // Generates realistic inventory records for each benchmark size.
    private List<InventoryItem> createInventory(int size) {
        List<InventoryItem> inventory = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            String baseName = ITEM_NAMES[i % ITEM_NAMES.length];
            String variant = VARIANTS[(i / ITEM_NAMES.length) % VARIANTS.length];

            int aisle = i / 25 + 1;
            int bay = i % 25 + 1;

            String description = baseName
                    + " for distribution center inventory. Stored in aisle A"
                    + String.format(Locale.ROOT, "%02d", aisle)
                    + ", bay B"
                    + String.format(Locale.ROOT, "%02d", bay) + ".";

            inventory.add(new InventoryItem(
                    i + 1,
                    baseName + " - " + variant,
                    (i * 7) % 251,
                    "2026-11-01",
                    description
            ));
        }

        return inventory;
    }

    // Measures inventory creation independently from search execution.
    private long medianBuildTime(int size) {
        long[] measurements = new long[BUILD_MEASURED_RUNS];

        for (int i = 0; i < BUILD_WARMUP_RUNS; i++) {
            createInventory(size);
        }

        for (int i = 0; i < BUILD_MEASURED_RUNS; i++) {
            long start = System.nanoTime();
            List<InventoryItem> inventory = createInventory(size);
            measurements[i] = System.nanoTime() - start;
            resultCount = inventory.size();
        }

        Arrays.sort(measurements);
        return measurements[BUILD_MEASURED_RUNS / 2];
    }

    // Measures how long it takes to construct the precomputed search index.
    private long medianIndexBuildTime(List<InventoryItem> inventory) {
        long[] measurements = new long[BUILD_MEASURED_RUNS];

        for (int i = 0; i < BUILD_WARMUP_RUNS; i++) {
            new InventorySearchIndex(inventory);
        }

        for (int i = 0; i < BUILD_MEASURED_RUNS; i++) {
            long start = System.nanoTime();
            InventorySearchIndex index = new InventorySearchIndex(inventory);
            measurements[i] = System.nanoTime() - start;
            resultCount = inventory.size();
        }

        Arrays.sort(measurements);
        return measurements[BUILD_MEASURED_RUNS / 2];
    }

    // Measures the original linear search implementation.
    private long medianLinearSearchTime(
            List<InventoryItem> inventory,
            String query) {

        long[] measurements = new long[MEASURED_RUNS];

        for (int i = 0; i < WARMUP_RUNS; i++) {
            resultCount =
                    InventoryAlgorithms.searchInventory(inventory, query).size();
        }

        for (int i = 0; i < MEASURED_RUNS; i++) {
            long start = System.nanoTime();

            List<InventoryItem> results =
                    InventoryAlgorithms.searchInventory(inventory, query);

            measurements[i] = System.nanoTime() - start;
            resultCount = results.size();
        }

        Arrays.sort(measurements);
        return measurements[MEASURED_RUNS / 2];
    }

    // Measures searches using an index that has already been constructed.
    private long medianIndexedSearchTime(
            InventorySearchIndex index,
            String query) {

        long[] measurements = new long[MEASURED_RUNS];

        for (int i = 0; i < WARMUP_RUNS; i++) {
            resultCount = index.search(query).size();
        }

        for (int i = 0; i < MEASURED_RUNS; i++) {
            long start = System.nanoTime();

            List<InventoryItem> results = index.search(query);

            measurements[i] = System.nanoTime() - start;
            resultCount = results.size();
        }

        Arrays.sort(measurements);
        return measurements[MEASURED_RUNS / 2];
    }

    @Test
    public void benchmarkInventorySearch() {
        int[] sizes = {100, 1000, 10000, 50000};

        System.out.println();
        System.out.println("WAREHOUSE INVENTORY SEARCH COMPARISON");
        System.out.println("Median measurements in milliseconds");

        System.out.println();
        System.out.println("DATASET CREATION");
        System.out.println("Items | Creation time");

        for (int size : sizes) {
            long buildTime = medianBuildTime(size);

            System.out.printf(
                    Locale.ROOT,
                    "%,d | %.4f%n",
                    size,
                    buildTime / 1_000_000.0
            );
        }

        System.out.println();
        System.out.println("INDEX CONSTRUCTION");
        System.out.println("Items | Index build time");

        for (int size : sizes) {
            List<InventoryItem> inventory = createInventory(size);
            long buildTime = medianIndexBuildTime(inventory);

            System.out.printf(
                    Locale.ROOT,
                    "%,d | %.4f%n",
                    size,
                    buildTime / 1_000_000.0
            );
        }

        System.out.println();
        System.out.println("SEARCH PERFORMANCE");
        System.out.println("Each cell shows median milliseconds (matching records)");
        System.out.println(
                "Items | Method | First match | Last match | No match"
        );

        for (int size : sizes) {
            List<InventoryItem> inventory = createInventory(size);
            InventorySearchIndex index =
                    new InventorySearchIndex(inventory);

            String firstMatch = "Aisle A01, bay B01";

            int lastAisle = ((size - 1) / 25) + 1;
            int lastBay = ((size - 1) % 25) + 1;

            String lastMatch = String.format(
                    Locale.ROOT,
                    "Aisle A%02d, bay B%02d",
                    lastAisle,
                    lastBay
            );

            String noMatch = "Unlisted warehouse component";

            // Confirm that both implementations return the same match counts.
            for (String query : new String[]{
                    firstMatch, lastMatch, noMatch
            }) {
                int linearCount =
                        InventoryAlgorithms.searchInventory(
                                inventory, query).size();

                int indexedCount = index.search(query).size();

                if (linearCount != indexedCount) {
                    throw new AssertionError(
                            "Search results differ for query: " + query);
                }
            }

            printSearchResults(
                    size,
                    "Linear",
                    medianLinearSearchTime(inventory, firstMatch),
                    medianLinearSearchTime(inventory, lastMatch),
                    medianLinearSearchTime(inventory, noMatch),
                    InventoryAlgorithms.searchInventory(inventory, firstMatch).size(),
                    InventoryAlgorithms.searchInventory(inventory, lastMatch).size(),
                    InventoryAlgorithms.searchInventory(inventory, noMatch).size()
            );

            printSearchResults(
                    size,
                    "Indexed",
                    medianIndexedSearchTime(index, firstMatch),
                    medianIndexedSearchTime(index, lastMatch),
                    medianIndexedSearchTime(index, noMatch),
                    index.search(firstMatch).size(),
                    index.search(lastMatch).size(),
                    index.search(noMatch).size()
            );
        }
    }

    // Prints comparable measurements for one search implementation.
    private void printSearchResults(
            int size,
            String method,
            long firstTime,
            long lastTime,
            long noMatchTime,
            int firstCount,
            int lastCount,
            int noMatchCount) {

        System.out.printf(
                Locale.ROOT,
                "%,d | %s | %.4f (%d) | %.4f (%d) | %.4f (%d)%n",
                size,
                method,
                firstTime / 1_000_000.0,
                firstCount,
                lastTime / 1_000_000.0,
                lastCount,
                noMatchTime / 1_000_000.0,
                noMatchCount
        );
    }
}
