package com.zybooks.inventoryapp;

import android.Manifest;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

// Lets the user grant or deny SEND_SMS permission and save the alert phone number.
public class SmsPermissionsActivity extends AppCompatActivity {

    private MaterialCardView cardSmsStatus;
    private TextView textSmsPermissionState;
    private TextInputEditText editSmsPhone;

    // Handle the Android runtime SMS permission dialog result
    private final ActivityResultLauncher<String> requestSmsPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                updatePermissionStatusUi();
                if (isGranted) {
                    Toast.makeText(this, R.string.sms_status_granted, Toast.LENGTH_SHORT).show();
                } else {
                    // Keep the rest of the app working without SMS if the user taps Deny
                    Toast.makeText(this, R.string.sms_status_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_permissions);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSms);
        toolbar.setNavigationOnClickListener(v -> finish());

        cardSmsStatus = findViewById(R.id.cardSmsStatus);
        textSmsPermissionState = findViewById(R.id.textSmsPermissionState);
        editSmsPhone = findViewById(R.id.editSmsPhone);
        // Load the saved supervisor phone number, or fall back to the default number on first open
        editSmsPhone.setText(SmsAlertHelper.getAlertPhone(this));

        MaterialButton btnRequestSmsPermission = findViewById(R.id.btnRequestSmsPermission);
        MaterialButton btnPreviewSmsAlert = findViewById(R.id.btnPreviewSmsAlert);
        MaterialButton btnBackToInventory = findViewById(R.id.btnBackToInventory);

        btnRequestSmsPermission.setOnClickListener(v -> {
            saveEnteredPhone();
            checkOrRequestSmsPermission();
        });
        btnPreviewSmsAlert.setOnClickListener(v -> {
            saveEnteredPhone();
            sendTestSmsAlert();
        });
        btnBackToInventory.setOnClickListener(v -> finish());

        updatePermissionStatusUi();
    }

    // Recheck permission in case the user changed it in Android system settings
    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStatusUi();
    }

    // Save any typed phone number edits when leaving this screen
    @Override
    protected void onPause() {
        super.onPause();
        saveEnteredPhone();
    }

    private void saveEnteredPhone() {
        String phone = editSmsPhone.getText() == null ? "" : editSmsPhone.getText().toString().trim();
        SmsAlertHelper.saveAlertPhone(this, phone);
    }

    // Trigger the system dialog only if SEND_SMS is not already granted
    private void checkOrRequestSmsPermission() {
        if (SmsAlertHelper.hasSmsPermission(this)) {
            updatePermissionStatusUi();
            Toast.makeText(this, R.string.sms_status_granted, Toast.LENGTH_SHORT).show();
        } else {
            requestSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
        }
    }

    // Send a test alert when allowed, or prompt for permission first
    private void sendTestSmsAlert() {
        if (!SmsAlertHelper.hasSmsPermission(this)) {
            requestSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
            return;
        }

        String phone = SmsAlertHelper.getAlertPhone(this);
        String body = getString(R.string.sms_test_body);
        boolean sent = SmsAlertHelper.sendSmsMessage(this, phone, body);

        if (sent) {
            Toast.makeText(this, getString(R.string.sms_test_sent, phone), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, getString(R.string.sms_test_unavailable, phone), Toast.LENGTH_LONG).show();
        }
    }

    // Switch the status card between green (allowed) and red (denied)
    private void updatePermissionStatusUi() {
        if (SmsAlertHelper.hasSmsPermission(this)) {
            cardSmsStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.success_green_bg));
            cardSmsStatus.setStrokeColor(ContextCompat.getColor(this, R.color.success_green));
            textSmsPermissionState.setText(R.string.sms_status_granted);
            textSmsPermissionState.setTextColor(ContextCompat.getColor(this, R.color.success_green));
        } else {
            cardSmsStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.alert_red_bg));
            cardSmsStatus.setStrokeColor(ContextCompat.getColor(this, R.color.alert_red_border));
            textSmsPermissionState.setText(R.string.sms_status_denied);
            textSmsPermissionState.setTextColor(ContextCompat.getColor(this, R.color.alert_red));
        }
    }
}
