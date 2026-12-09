package com.zybooks.inventoryapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Add/edit form that validates item details and sends them back to InventoryActivity to save.
public class ItemDetailActivity extends AppCompatActivity {

    public static final String EXTRA_POSITION = "com.zybooks.inventoryapp.EXTRA_POSITION";
    public static final String EXTRA_ITEM_NAME = "com.zybooks.inventoryapp.EXTRA_ITEM_NAME";
    public static final String EXTRA_ITEM_QUANTITY = "com.zybooks.inventoryapp.EXTRA_ITEM_QUANTITY";
    public static final String EXTRA_ITEM_NOTES = "com.zybooks.inventoryapp.EXTRA_ITEM_NOTES";

    private TextInputLayout layoutItemName;
    private TextInputLayout layoutItemQuantity;
    private TextInputEditText editItemName;
    private TextInputEditText editItemQuantity;
    private TextInputEditText editItemNotes;
    private int editPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbarItemDetail);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutItemName = findViewById(R.id.layoutItemName);
        layoutItemQuantity = findViewById(R.id.layoutItemQuantity);
        editItemName = findViewById(R.id.editItemName);
        editItemQuantity = findViewById(R.id.editItemQuantity);
        editItemNotes = findViewById(R.id.editItemNotes);

        Intent incoming = getIntent();
        // Reuse this screen for both adding and editing based on whether a position was passed in
        if (incoming != null && incoming.hasExtra(EXTRA_POSITION)) {
            editPosition = incoming.getIntExtra(EXTRA_POSITION, -1);
            toolbar.setTitle(R.string.edit_item_title);

            String existingName = incoming.getStringExtra(EXTRA_ITEM_NAME);
            int existingQty = incoming.getIntExtra(EXTRA_ITEM_QUANTITY, 0);
            String existingNotes = incoming.getStringExtra(EXTRA_ITEM_NOTES);

            if (existingName != null) {
                editItemName.setText(existingName);
            }
            editItemQuantity.setText(String.valueOf(existingQty));
            if (existingNotes != null) {
                editItemNotes.setText(existingNotes);
            }
        } else {
            toolbar.setTitle(R.string.add_item_title);
        }

        MaterialButton btnCancel = findViewById(R.id.btnCancel);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveItem());
    }

    // Validate name and non-negative quantity before returning the result intent
    private void saveItem() {
        layoutItemName.setError(null);
        layoutItemQuantity.setError(null);

        String name = editItemName.getText() == null ? "" : editItemName.getText().toString().trim();
        String qtyText = editItemQuantity.getText() == null ? "" : editItemQuantity.getText().toString().trim();
        String notes = editItemNotes.getText() == null ? "" : editItemNotes.getText().toString().trim();

        boolean valid = true;
        if (name.isEmpty()) {
            layoutItemName.setError(getString(R.string.detail_error_name));
            valid = false;
        }

        // Make sure the quantity is a whole number that is zero or higher
        int quantity = 0;
        try {
            quantity = Integer.parseInt(qtyText);
            if (quantity < 0) {
                layoutItemQuantity.setError(getString(R.string.detail_error_quantity));
                valid = false;
            }
        } catch (NumberFormatException e) {
            layoutItemQuantity.setError(getString(R.string.detail_error_quantity));
            valid = false;
        }

        if (!valid) {
            return;
        }

        // Send validated values back to InventoryActivity so database writes stay centralized
        Intent result = new Intent();
        result.putExtra(EXTRA_POSITION, editPosition);
        result.putExtra(EXTRA_ITEM_NAME, name);
        result.putExtra(EXTRA_ITEM_QUANTITY, quantity);
        result.putExtra(EXTRA_ITEM_NOTES, notes);
        setResult(RESULT_OK, result);
        finish();
    }
}
