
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

import com.example.warehouseinventory.data.InventoryRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Activity for adding new inventory items through the REST API.
public class AddItemActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private InventoryRepository inventoryRepository;

    private EditText nameInput, qtyInput, descriptionInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);

        getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // Initialize database helper for audit logging.
        dbHelper = new DatabaseHelper(this);

        // Initialize API repository.
        inventoryRepository = new InventoryRepository();

        // Configure Toolbar.
        Toolbar toolbar = findViewById(R.id.addItemToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Handle system bar insets.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.addItemAppBarLayout),
                (v, insets) -> {
                    Insets insetsToApply = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );
                    v.setPadding(0, insetsToApply.top, 0, 0);
                    return insets;
                }
        );

        // Initialize input fields.
        nameInput = findViewById(R.id.itemNameInput);
        qtyInput = findViewById(R.id.itemQuantityInput);
        descriptionInput = findViewById(R.id.itemDescriptionInput);

        // Configure Save button.
        Button saveButton = findViewById(R.id.saveButton);

        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String qtyStr = qtyInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            // Validate required fields.
            if (name.isEmpty() || qtyStr.isEmpty()) {
                Toast.makeText(
                        this,
                        R.string.error_fill_name_qty,
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            // Validate quantity.
            int qty;

            try {
                qty = Integer.parseInt(qtyStr);

                if (qty < 0) {
                    Toast.makeText(
                            this,
                            "Quantity cannot be negative.",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(
                        this,
                        "Please enter a valid quantity.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            // Generate current date.
            String date = new SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.getDefault()
            ).format(new Date());

            // Create inventory item for the API.
            InventoryItem newItem = new InventoryItem(
                    0,
                    name,
                    qty,
                    date,
                    description
            );

            // Prevent duplicate submissions.
            saveButton.setEnabled(false);

            // Send item to the REST API.
            inventoryRepository.createItem(
                    newItem,
                    new InventoryRepository.InventoryCallback<InventoryItem>() {

                        @Override
                        public void onSuccess(InventoryItem createdItem) {

                            // Record the creation event in the local audit log.
                            SharedPreferences prefs = getSharedPreferences(
                                    "app_prefs",
                                    MODE_PRIVATE
                            );

                            String user = prefs.getString(
                                    "current_user",
                                    "unknown"
                            );

                            dbHelper.addLog(
                                    name,
                                    "CREATED",
                                    qty,
                                    user
                            );

                            Toast.makeText(
                                    AddItemActivity.this,
                                    R.string.msg_item_saved,
                                    Toast.LENGTH_SHORT
                            ).show();

                            // Return to inventory screen.
                            // MainActivity will refresh its inventory list.
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            saveButton.setEnabled(true);

                            Toast.makeText(
                                    AddItemActivity.this,
                                    "Unable to save item: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
