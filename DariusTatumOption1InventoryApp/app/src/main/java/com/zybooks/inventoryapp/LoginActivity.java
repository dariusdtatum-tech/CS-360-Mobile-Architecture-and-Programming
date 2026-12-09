package com.zybooks.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Handles staff sign-in and new account registration against the local SQLite database.
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_USERNAME = "com.zybooks.inventoryapp.EXTRA_USERNAME";

    private TextInputLayout layoutUsername;
    private TextInputLayout layoutPassword;
    private TextInputEditText editUsername;
    private TextInputEditText editPassword;
    private TextView textAuthStatus;
    private InventoryDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new InventoryDatabaseHelper(this);

        layoutUsername = findViewById(R.id.layoutUsername);
        layoutPassword = findViewById(R.id.layoutPassword);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        textAuthStatus = findViewById(R.id.textAuthStatus);

        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnCreateAccount = findViewById(R.id.btnCreateAccount);

        // Both buttons run through handleAuth() with a flag for existing login vs new account
        btnLogin.setOnClickListener(v -> handleAuth(false));
        btnCreateAccount.setOnClickListener(v -> handleAuth(true));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close the SQLite helper when leaving the login screen
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void handleAuth(boolean isNewAccount) {
        // Clear old field errors before running a new validation pass
        layoutUsername.setError(null);
        layoutPassword.setError(null);

        String username = editUsername.getText() == null ? "" : editUsername.getText().toString().trim();
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString().trim();

        // Require both fields before querying SQLite
        if (username.isEmpty() || password.isEmpty()) {
            showAuthError(R.string.auth_error_empty);
            if (username.isEmpty()) {
                layoutUsername.setError(getString(R.string.hint_username));
            }
            if (password.isEmpty()) {
                layoutPassword.setError(getString(R.string.hint_password));
            }
            return;
        }

        if (isNewAccount) {
            // Stop duplicate usernames from overwriting an existing account
            if (dbHelper.userExists(username)) {
                showAuthError(R.string.auth_error_exists);
                layoutUsername.setError(getString(R.string.auth_error_exists));
                return;
            }

            if (!dbHelper.createUser(username, password)) {
                showAuthError(R.string.auth_error_create_failed);
                return;
            }

            textAuthStatus.setText(getString(R.string.auth_account_created, username));
            textAuthStatus.setTextColor(ContextCompat.getColor(this, R.color.success_green));
        } else if (!dbHelper.authenticateUser(username, password)) {
            // Reject unknown usernames or wrong passwords
            showAuthError(R.string.auth_error_invalid);
            layoutPassword.setError(getString(R.string.auth_error_invalid));
            return;
        }

        // Open the main inventory grid and finish login so Back does not return here
        Intent intent = new Intent(this, InventoryActivity.class);
        intent.putExtra(EXTRA_USERNAME, username);
        startActivity(intent);
        finish();
    }

    private void showAuthError(int messageResId) {
        textAuthStatus.setText(messageResId);
        textAuthStatus.setTextColor(ContextCompat.getColor(this, R.color.alert_red));
    }
}
