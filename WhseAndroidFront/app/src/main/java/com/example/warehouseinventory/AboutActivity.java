package com.example.warehouseinventory;

import android.os.Bundle;
import android.view.WindowManager;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Activity that displays information about the application, including the version,
// developer attribution, and third-party asset credits.
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge display to allow content to flow under system bars
        EdgeToEdge.enable(this);
        
        // Configure the window to allow content to be drawn in the display cutout area
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Initialize and setup the action bar (Toolbar)
        Toolbar toolbar = findViewById(R.id.aboutToolbar);
        setSupportActionBar(toolbar);
        
        // Enable the 'Up' button in the action bar for back navigation
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Apply window insets to the AppBarLayout to ensure correct padding for system bars (status bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.aboutAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            // Only apply top padding to push content below the status bar
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });
    }

    // Handles the behavior of the 'Up' button in the action bar.
    // Triggers the default back button behavior.
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
