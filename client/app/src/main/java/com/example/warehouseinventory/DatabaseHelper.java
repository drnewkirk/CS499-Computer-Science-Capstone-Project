package com.example.warehouseinventory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// Database helper class that manages the SQLite database for users, inventory, and logs.
// Handles table creation, versioning, and CRUD (Create, Read, Update, Delete) operations.

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database name and version constants
    private static final String DATABASE_NAME = "warehouse.db";
    private static final int DATABASE_VERSION = 5;

    // Table and column names for User management
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_FIRST_NAME = "first_name";
    public static final String COLUMN_LAST_NAME = "last_name";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role"; 
    public static final String COLUMN_CAN_DELETE = "can_delete"; 

    // Table and column names for Inventory management
    public static final String TABLE_INVENTORY = "inventory";
    public static final String COLUMN_ITEM_ID = "id";
    public static final String COLUMN_ITEM_NAME = "name";
    public static final String COLUMN_ITEM_QTY = "quantity";
    public static final String COLUMN_ITEM_DATE = "date";
    public static final String COLUMN_ITEM_DESCRIPTION = "description";

    // Table and column names for Audit Logs
    public static final String TABLE_LOGS = "inventory_logs";
    public static final String COLUMN_LOG_ID = "id";
    public static final String COLUMN_LOG_ITEM = "item_name";
    public static final String COLUMN_LOG_EVENT = "event"; // e.g., CREATED, DELETED, ADJUSTED
    public static final String COLUMN_LOG_QTY = "qty";
    public static final String COLUMN_LOG_USER = "user";
    public static final String COLUMN_LOG_TIME = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called when the database is created for the first time.
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL statement to create the users table
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT UNIQUE, " +
                COLUMN_FIRST_NAME + " TEXT, " +
                COLUMN_LAST_NAME + " TEXT, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_ROLE + " TEXT, " +
                COLUMN_CAN_DELETE + " INTEGER DEFAULT 0)";
        db.execSQL(createUserTable);

        // SQL statement to create the inventory table
        String createInventoryTable = "CREATE TABLE " + TABLE_INVENTORY + " (" +
                COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ITEM_NAME + " TEXT, " +
                COLUMN_ITEM_QTY + " INTEGER, " +
                COLUMN_ITEM_DATE + " TEXT, " +
                COLUMN_ITEM_DESCRIPTION + " TEXT)";
        db.execSQL(createInventoryTable);

        // SQL statement to create the logs table for activity tracking
        String createLogTable = "CREATE TABLE " + TABLE_LOGS + " (" +
                COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LOG_ITEM + " TEXT, " +
                COLUMN_LOG_EVENT + " TEXT, " +
                COLUMN_LOG_QTY + " INTEGER, " +
                COLUMN_LOG_USER + " TEXT, " +
                COLUMN_LOG_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createLogTable);
    }

    // Called when the database needs to be upgraded (e.g., schema changes).
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop existing tables and recreate them (Note: In production, migration scripts should be used)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVENTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
        onCreate(db);
    }

    // --- LOGS SECTION ---

    // Records an action performed on an inventory item into the log table.
    // Returns true if the log entry was successfully created.
    public boolean addLog(String itemName, String event, int qty, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LOG_ITEM, itemName);
        values.put(COLUMN_LOG_EVENT, event);
        values.put(COLUMN_LOG_QTY, qty);
        values.put(COLUMN_LOG_USER, username);
        long result = db.insert(TABLE_LOGS, null, values);
        return result != -1;
    }

    // Retrieves all logs from the database, ordered by most recent first.
    public Cursor getAllLogs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_LOGS + " ORDER BY " + COLUMN_LOG_TIME + " DESC", null);
    }

    // Retrieves the most recent log entry for a specific item.
    public Cursor getLastLogForItem(String itemName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_LOGS, null, COLUMN_LOG_ITEM + " = ?", new String[]{itemName}, null, null, COLUMN_LOG_TIME + " DESC", "1");
    }

    // --- USER CRUD SECTION ---

    // Adds a new user to the database.
    public boolean addUser(String username, String firstName, String lastName, String password, String role, int canDelete) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_FIRST_NAME, firstName);
        values.put(COLUMN_LAST_NAME, lastName);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, role); 
        values.put(COLUMN_CAN_DELETE, canDelete); 
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Checks if a username already exists in the database.
    public boolean isUserExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Returns the total number of users registered.
    public int getUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT count(*) FROM " + TABLE_USERS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // Returns the number of users with administrative privileges.
    public int getAdminCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT count(*) FROM " + TABLE_USERS + " WHERE " + COLUMN_ROLE + " = 'admin'", null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // Ensures at least one admin exists in the database. If not, creates a default admin account.
    public void ensureAdminExists() {
        if (getAdminCount() == 0) {
            addUser("admin", "Default", "Admin", "1111", "admin", 1);
        }
    }

    // Validates user credentials for login.
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Uses case-insensitive comparison for the username
        String selection = COLUMN_USERNAME + " = ? COLLATE NOCASE AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // Retrieves all stored data for a specific user.
    public Cursor getUserData(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        //Needed to make user login not cases sensitive
        String selection = COLUMN_USERNAME + " = ? COLLATE NOCASE";
        String[] selectionArgs = {username};
        return db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
    }

    // Retrieves all users from the users table.
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
    }

    // Updates a user's role and delete permissions.
    public boolean updateUserRoleAndPermission(int id, String role, int canDelete) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROLE, role);
        values.put(COLUMN_CAN_DELETE, canDelete);
        return db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // Resets a user's password/PIN.
    public boolean resetUserPassword(int id, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        return db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // --- INVENTORY CRUD SECTION ---

    // Adds a new inventory item to the inventory table.
    public boolean addItem(String name, int qty, String date, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ITEM_NAME, name);
        values.put(COLUMN_ITEM_QTY, qty);
        values.put(COLUMN_ITEM_DATE, date);
        values.put(COLUMN_ITEM_DESCRIPTION, description);
        long result = db.insert(TABLE_INVENTORY, null, values);
        return result != -1;
    }

    // Retrieves all items from the inventory table.
    public Cursor getAllItems() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_INVENTORY, null);
    }

    // Updates the details and quantity of an existing inventory item.
    public boolean updateItem(int id, String name, int qty, String date, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ITEM_NAME, name);
        values.put(COLUMN_ITEM_QTY, qty);
        values.put(COLUMN_ITEM_DATE, date);
        values.put(COLUMN_ITEM_DESCRIPTION, description);
        int result = db.update(TABLE_INVENTORY, values, COLUMN_ITEM_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Deletes an item from the inventory table by its ID.
    // Returns true if at least one row was removed.
    public boolean deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_INVENTORY, COLUMN_ITEM_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}
