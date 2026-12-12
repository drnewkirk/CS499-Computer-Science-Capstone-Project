/*
 * MainActivity.java
 * Danny Newkirk
 * SNHU CS-499
 * Latest Revision: December 12, 2026
 * Version: 3.0
 *
 * Description: Provides the main dashboard for navigating
 * inventory management and local activity history.
 */

package com.example.warehouseinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Configure the toolbar.
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Adjust padding for system bars and display cutouts.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainAppBarLayout),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    v.setPadding(0, systemBars.top, 0, 0);
                    return insets;
                }
        );

        // Open the add item screen.
        findViewById(R.id.cardAddItem).setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class))
        );

        // Open the inventory search screen.
        findViewById(R.id.cardSearchItem).setOnClickListener(v ->
                startActivity(new Intent(this, SearchItemActivity.class))
        );

        // Open the local activity history.
        findViewById(R.id.cardHistory).setOnClickListener(v ->
                startActivity(new Intent(this, FullReportActivity.class))
        );
    }

    // Inflates the dashboard options menu.
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // Handles dashboard menu selections.
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Clears the current session and returns to login.
    private void logout() {
        SharedPreferences prefs =
                getSharedPreferences("app_prefs", MODE_PRIVATE);

        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
