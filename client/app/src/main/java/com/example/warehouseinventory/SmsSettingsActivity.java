package com.example.warehouseinventory;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.WindowManager;
import com.google.android.material.switchmaterial.SwitchMaterial;

// Activity that manages SMS alert preferences and handles runtime permission requests for telephony.
public class SmsSettingsActivity extends AppCompatActivity {

    private SwitchMaterial smsSwitch;
    private TextView permissionStatusText;
    private TextView telephonyStatusText;
    private SharedPreferences prefs;

    private static final int SMS_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_settings);

        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        // toolbar with back button
        Toolbar toolbar = findViewById(R.id.smsSettingsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.smsAppBarLayout), (v, insets) -> {
            Insets insetsToApply = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, insetsToApply.top, 0, 0);
            return insets;
        });

        // init components
        smsSwitch = findViewById(R.id.smsSwitch);
        permissionStatusText = findViewById(R.id.permissionStatusText);
        telephonyStatusText = findViewById(R.id.telephonyStatusText);

        // check hardware support
        checkTelephonyFeature();

        // initial ui sync
        updatePermissionUI();

        // TODO: Allow the user to customize the low-stock threshold (currently hardcoded at 5).
        // TODO: Allow customization of the alert destination phone number.

        // handle toggle logic
        smsSwitch.setOnClickListener(v -> {
            boolean hasPermission = hasSmsPermission();
            
            if (smsSwitch.isChecked()) {
                if (!hasPermission) {
                    // force off and ask for permission
                    smsSwitch.setChecked(false);
                    requestSmsPermission();
                } else {
                    // granted - save preference
                    setSmsPreference(true);
                    updatePermissionUI();
                }
            } else {
                // turned off manually
                setSmsPreference(false);
                updatePermissionUI();
            }
        });
    }

    private void setSmsPreference(boolean enabled) {
        prefs.edit().putBoolean("sms_enabled", enabled).apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // check status again if user came back from system settings
        updatePermissionUI();
    }

    // check if cellular is available
    private void checkTelephonyFeature() {
        if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
            telephonyStatusText.setText(R.string.telephony_feature_available);
            telephonyStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
        } else {
            telephonyStatusText.setText(R.string.telephony_feature_not_available);
            telephonyStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        }
    }

    // check system permission
    private boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    // trigger permission prompt
    private void requestSmsPermission() {
        // Citation: https://developer.android.com/training/permissions/requesting
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.SEND_SMS},
                SMS_PERMISSION_CODE
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            setSmsPreference(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
            updatePermissionUI();
        }
    }

    // sync ui with actual permission status and preference
    private void updatePermissionUI() {
        boolean hasPermission = hasSmsPermission();
        boolean isEnabled = prefs.getBoolean("sms_enabled", false);

        if (hasPermission) {
            permissionStatusText.setText(R.string.permission_status_granted);
            permissionStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            smsSwitch.setChecked(isEnabled);
        } else {
            permissionStatusText.setText(R.string.permission_status_denied);
            permissionStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            smsSwitch.setChecked(false);
            if (isEnabled) setSmsPreference(false);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // handle back arrow click
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}