/*
 * DatabaseHelper.java
 * Danny Newkirk
 * SNHU CS-499
 * Latest Revision: December 12, 2026
 * Version: 2.0
 *
 * Description: Manages local inventory activity logs using SQLite.
 * Authentication and inventory storage are handled by the backend API.
 */

package com.example.warehouseinventory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "warehouse.db";
    private static final int DATABASE_VERSION = 6;

    // Activity log table and columns.
    public static final String TABLE_LOGS = "inventory_logs";
    public static final String COLUMN_LOG_ID = "id";
    public static final String COLUMN_LOG_ITEM = "item_name";
    public static final String COLUMN_LOG_EVENT = "event";
    public static final String COLUMN_LOG_QTY = "qty";
    public static final String COLUMN_LOG_USER = "user";
    public static final String COLUMN_LOG_TIME = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creates the activity log table on fresh installations.
    @Override
    public void onCreate(SQLiteDatabase db) {
        createLogTable(db);
    }

    // Creates the table without overwriting existing activity logs.
    private void createLogTable(SQLiteDatabase db) {
        String createLogTable = "CREATE TABLE IF NOT EXISTS " + TABLE_LOGS + " (" +
                COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LOG_ITEM + " TEXT, " +
                COLUMN_LOG_EVENT + " TEXT, " +
                COLUMN_LOG_QTY + " INTEGER, " +
                COLUMN_LOG_USER + " TEXT, " +
                COLUMN_LOG_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

        db.execSQL(createLogTable);
    }

    // Removes obsolete tables while preserving existing activity logs.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 6) {
            db.execSQL("DROP TABLE IF EXISTS users");
            db.execSQL("DROP TABLE IF EXISTS inventory");

            createLogTable(db);
        }
    }

    // Records an inventory activity.
    public boolean addLog(String itemName, String event, int qty, String username) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_LOG_ITEM, itemName);
        values.put(COLUMN_LOG_EVENT, event);
        values.put(COLUMN_LOG_QTY, qty);
        values.put(COLUMN_LOG_USER, username);

        long result = db.insert(TABLE_LOGS, null, values);

        return result != -1;
    }

    // Retrieves all activity logs, starting with the most recent.
    public Cursor getAllLogs() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_LOGS +
                        " ORDER BY " + COLUMN_LOG_TIME + " DESC",
                null
        );
    }

    // Retrieves the most recent activity for a specific item.
    public Cursor getLastLogForItem(String itemName) {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_LOGS,
                null,
                COLUMN_LOG_ITEM + " = ?",
                new String[]{itemName},
                null,
                null,
                COLUMN_LOG_TIME + " DESC",
                "1"
        );
    }
}