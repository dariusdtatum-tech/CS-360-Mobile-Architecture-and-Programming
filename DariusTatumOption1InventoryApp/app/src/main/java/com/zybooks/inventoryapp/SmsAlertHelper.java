package com.zybooks.inventoryapp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;

// Keeps SMS permission checks, the saved supervisor number, and SmsManager calls in one place.
public final class SmsAlertHelper {

    private static final String PREFS_NAME = "warehouse_inventory_prefs";
    private static final String KEY_ALERT_PHONE = "sms_alert_phone";

    private SmsAlertHelper() {
    }

    // Check whether the user has currently granted SEND_SMS
    public static boolean hasSmsPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // Store the supervisor phone number locally in SharedPreferences
    public static void saveAlertPhone(Context context, String phone) {
        String cleaned = phone == null ? "" : phone.trim();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_ALERT_PHONE, cleaned).apply();
    }

    // Return the saved number, or fall back to the default test number if blank
    public static String getAlertPhone(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_ALERT_PHONE, "");
        if (saved == null || saved.trim().isEmpty()) {
            return context.getString(R.string.sms_default_phone);
        }
        return saved.trim();
    }

    // Send a zero-stock SMS alert when allowed, or return false so the caller can show a toast
    public static boolean sendZeroStockSms(Context context, String itemName) {
        String phone = getAlertPhone(context);
        String message = context.getString(R.string.sms_zero_stock_body, itemName);
        return sendSmsMessage(context, phone, message);
    }

    public static boolean sendSmsMessage(Context context, String rawPhone, String message) {
        if (!hasSmsPermission(context)) {
            return false;
        }

        // Strip dashes and spaces so SmsManager accepts numbers formatted like 555-0199
        String phone = rawPhone == null ? "" : rawPhone.replaceAll("[^0-9+]", "");
        if (phone.isEmpty()) {
            phone = context.getString(R.string.sms_default_phone).replaceAll("[^0-9+]", "");
        }

        try {
            SmsManager smsManager = getSmsManager(context);
            if (smsManager == null) {
                return false;
            }
            smsManager.sendTextMessage(phone, null, message, null, null);
            return true;
        } catch (Exception e) {
            // Do not crash the app on tablets or emulators without telephony support
            return false;
        }
    }

    // Android 12 (API 31) deprecated getDefault(), so pick the API based on OS version
    @SuppressWarnings("deprecation")
    private static SmsManager getSmsManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.getSystemService(SmsManager.class);
        }
        return SmsManager.getDefault();
    }
}
