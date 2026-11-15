package com.example.warehouseinventory;

import android.database.Cursor;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

// Activity that displays a comprehensive history of all inventory-related events (audit logs).
public class FullReportActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LogAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge support for modern UI layout
        EdgeToEdge.enable(this);
        
        // Setup cutout support for consistent top-of-screen rendering
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_report);

        // Initialize database access helper
        dbHelper = new DatabaseHelper(this);

        // Configure the Toolbar with back navigation enabled
        Toolbar toolbar = findViewById(R.id.fullReportToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust AppBarLayout padding to account for the status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reportAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Setup the RecyclerView and its adapter to display log entries
        RecyclerView recyclerView = findViewById(R.id.logRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LogAdapter();
        recyclerView.setAdapter(adapter);

        // Initial load of audit logs from the database
        loadLogs();
    }

    // Queries the database for all logs and updates the UI adapter.
    private void loadLogs() {
        List<LogEntry> logList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllLogs();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Map database record columns to the LogEntry model
                String item = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_ITEM));
                String event = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_EVENT));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_QTY));
                String user = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_USER));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_TIME));
                logList.add(new LogEntry(item, event, qty, user, time));
            } while (cursor.moveToNext());
            cursor.close();
        }
        // Push the populated list to the adapter for display
        adapter.submitList(logList);
    }

    // Handles Toolbar Up navigation
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
