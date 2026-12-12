package com.example.warehouseinventory;

import java.util.Objects;

// Data model representing a registered user in the application.
// Contains profile details, credentials (abstracted), and system permissions.
public class UserInfo {
    // Primary key from the users database table
    private final int id;
    // Unique identifier for login purposes
    private final String username;
    // User's personal first name
    private final String firstName;
    // User's personal last name
    private final String lastName;
    // Assigned system role (e.g., admin, manager, user)
    private final String role;
    // Boolean flag (as int) indicating if the user is authorized to delete inventory items
    private final int canDelete;

    public UserInfo(int id, String username, String firstName, String lastName, String role, int canDelete) {
        this.id = id;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.canDelete = canDelete;
    }

    // Standard getter methods for user properties
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getRole() { return role; }

    // Logic to determine if two UserInfo objects represent the same data state
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserInfo userInfo = (UserInfo) o;
        return id == userInfo.id &&
                canDelete == userInfo.canDelete &&
                Objects.equals(username, userInfo.username) &&
                Objects.equals(firstName, userInfo.firstName) &&
                Objects.equals(lastName, userInfo.lastName) &&
                Objects.equals(role, userInfo.role);
    }

    // HashCode implementation for consistent object tracking
    @Override
    public int hashCode() {
        return Objects.hash(id, username, firstName, lastName, role, canDelete);
    }
}
