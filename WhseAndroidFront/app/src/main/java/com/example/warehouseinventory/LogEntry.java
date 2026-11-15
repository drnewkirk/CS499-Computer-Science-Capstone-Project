package com.example.warehouseinventory;

import java.util.Objects;

// Data model representing a single audit log entry in the inventory system.
// Captures who performed what action on which item and when.
public class LogEntry {
    // Name of the inventory item affected
    private final String itemName;
    // Type of action (e.g., CREATED, DELETED, ADJUSTED)
    private final String event;
    // Username of the person who performed the action
    private final String user;
    // System timestamp of when the event was recorded
    private final String timestamp;
    // Quantity associated with the event
    private final int qty;

    public LogEntry(String itemName, String event, int qty, String user, String timestamp) {
        this.itemName = itemName;
        this.event = event;
        this.qty = qty;
        this.user = user;
        this.timestamp = timestamp;
    }

    // Standard getter methods
    public String getItemName() { return itemName; }
    public String getEvent() { return event; }
    public String getUser() { return user; }
    public String getTimestamp() { return timestamp; }
    public int getQty() { return qty; }

    // Logic to compare two LogEntry objects for structural equality
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LogEntry logEntry = (LogEntry) o;
        return qty == logEntry.qty &&
                Objects.equals(itemName, logEntry.itemName) &&
                Objects.equals(event, logEntry.event) &&
                Objects.equals(user, logEntry.user) &&
                Objects.equals(timestamp, logEntry.timestamp);
    }

    // Standard hashCode implementation for object identification
    @Override
    public int hashCode() {
        return Objects.hash(itemName, event, user, timestamp, qty);
    }
}
