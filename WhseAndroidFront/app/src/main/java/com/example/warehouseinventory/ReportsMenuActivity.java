package com.example.warehouseinventory;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.card.MaterialCardView;

// Activity that serves as a selection menu for various inventory and activity reports.
public class ReportsMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable modern edge-to-edge layout
        EdgeToEdge.enable(this);
        
        // Handle window cutouts for consistent display
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports_menu);

        // Setup the Toolbar with back navigation enabled
        Toolbar toolbar = findViewById(R.id.reportsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust AppBarLayout padding to prevent status bar overlap
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reportsAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // TODO: Implement PDF/CSV export functionality.
        // TODO: Add an "Inventory Value" report (requires adding price fields to the database).
        // TODO: Implement date range selection for history reports.

        // Logic for opening the full inventory transaction logs
        findViewById(R.id.fullReportCard).setOnClickListener(v -> {
            Intent intent = new Intent(this, FullReportActivity.class);
            startActivity(intent);
        });

        // Placeholder for user-specific history tracking
        findViewById(R.id.userHistoryCard).setOnClickListener(v -> 
            Toast.makeText(this, getString(R.string.msg_coming_soon, "User History"), Toast.LENGTH_SHORT).show()
        );

        // Placeholder for item-specific history tracking
        findViewById(R.id.itemHistoryCard).setOnClickListener(v -> 
            Toast.makeText(this, getString(R.string.msg_coming_soon, "Item History"), Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    // Handles back arrow clicks via the Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
