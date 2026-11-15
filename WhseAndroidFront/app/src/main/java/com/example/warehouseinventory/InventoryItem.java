package com.example.warehouseinventory;

import java.util.Objects;

// Data model representing a single inventory item in the warehouse system.
public class InventoryItem {
    // Unique database ID for the item
    private final int id;
    // Name of the inventory item
    private String name;
    // Current stock quantity
    private int quantity;
    // Date the item was added or last modified
    private String date;
    // Detailed description of the item
    private String description;

    public InventoryItem(int id, String name, int quantity, String date, String description) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.date = date;
        this.description = description;
    }

    // Standard getter and setter methods
    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public String getDate() { return date; }
    public String getDescription() { return description; }

    public void setName(String name) { this.name = name; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setDate(String date) { this.date = date; }
    public void setDescription(String description) { this.description = description; }

    // Overridden equals method to allow for accurate item comparison in ListAdapters
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryItem that = (InventoryItem) o;
        return id == that.id &&
                quantity == that.quantity &&
                Objects.equals(name, that.name) &&
                Objects.equals(date, that.date) &&
                Objects.equals(description, that.description);
    }

    // HashCode implementation for consistent object identification in hashed collections
    @Override
    public int hashCode() {
        return Objects.hash(id, name, quantity, date, description);
    }
}
