package com.example.warehouseinventory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Activity for adding new inventory items to the database.
// Handles user input, data validation, and logging of the creation event.
public class AddItemActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText nameInput, qtyInput, descriptionInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable edge-to-edge support for modern UI rendering
        EdgeToEdge.enable(this);
        
        // Ensure content avoids being obscured by display cutouts (notches)
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // Initialize database access helper
        dbHelper = new DatabaseHelper(this);

        // Configure the Toolbar with a back (Up) navigation button
        Toolbar toolbar = findViewById(R.id.addItemToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Adjust layout padding to account for system status bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addItemAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // Initialize UI components for user input
        nameInput = findViewById(R.id.itemNameInput);
        qtyInput = findViewById(R.id.itemQuantityInput);
        descriptionInput = findViewById(R.id.itemDescriptionInput);

        // Configure the "Save" button logic
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> {
            // Retrieve and trim user input
            String name = nameInput.getText().toString().trim();
            String qtyStr = qtyInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            // Perform basic validation for required fields
            if (name.isEmpty() || qtyStr.isEmpty()) {
                Toast.makeText(this, R.string.error_fill_name_qty, Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert quantity and generate current date for the record
            int qty = Integer.parseInt(qtyStr);
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Attempt to insert the new item into the SQLite database
            if (dbHelper.addItem(name, qty, date, description)) {
                // Successfully added - Create an audit log entry
                SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String user = prefs.getString("current_user", "unknown");
                dbHelper.addLog(name, "CREATED", qty, user);

                // Notify user and close activity
                Toast.makeText(this, R.string.msg_item_saved, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                // Handle database insertion failure
                Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    // Handles the 'Up' button action by triggering standard back navigation.
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
