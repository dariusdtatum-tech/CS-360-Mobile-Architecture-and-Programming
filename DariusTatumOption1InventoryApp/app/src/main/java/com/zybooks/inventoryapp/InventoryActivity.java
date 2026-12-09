package com.zybooks.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

// Shows the floor inventory in a 2-column grid and saves every CRUD change to SQLite.
public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.OnItemActionListener {

    private final List<InventoryItem> inventoryItems = new ArrayList<>();
    private InventoryDatabaseHelper dbHelper;
    private InventoryAdapter adapter;
    private TextView textTrackedCount;
    private TextView textEmptyInventory;

    // Receive new or edited item data back from ItemDetailActivity and write it to SQLite
    private final ActivityResultLauncher<Intent> itemDetailLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    int editPosition = data.getIntExtra(ItemDetailActivity.EXTRA_POSITION, -1);
                    String name = data.getStringExtra(ItemDetailActivity.EXTRA_ITEM_NAME);
                    int quantity = data.getIntExtra(ItemDetailActivity.EXTRA_ITEM_QUANTITY, 0);
                    String notes = data.getStringExtra(ItemDetailActivity.EXTRA_ITEM_NOTES);

                    if (name == null) {
                        return;
                    }

                    // Update the existing row when editing, or insert a new row at the top of the grid
                    if (editPosition >= 0 && editPosition < inventoryItems.size()) {
                        InventoryItem existing = inventoryItems.get(editPosition);
                        if (dbHelper.updateItem(existing.getId(), name, quantity, notes)) {
                            existing.setName(name);
                            existing.setQuantity(quantity);
                            existing.setNotes(notes);
                            adapter.notifyItemChanged(editPosition);
                            if (quantity == 0) {
                                handleZeroStockAlert(existing);
                            }
                        }
                    } else {
                        long insertedId = dbHelper.insertItem(name, quantity, notes);
                        if (insertedId != -1L) {
                            InventoryItem created = new InventoryItem(insertedId, name, quantity, notes);
                            inventoryItems.add(0, created);
                            adapter.notifyItemInserted(0);
                            updateHeaderAndEmptyState();
                            if (quantity == 0) {
                                handleZeroStockAlert(created);
                            }
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        dbHelper = new InventoryDatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarInventory);
        // Toolbar actions open the SMS settings screen or sign out back to LoginActivity
        toolbar.setOnMenuItemClickListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.action_sms) {
                startActivity(new Intent(this, SmsPermissionsActivity.class));
                return true;
            } else if (itemId == R.id.action_logout) {
                Intent loginIntent = new Intent(this, LoginActivity.class);
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(loginIntent);
                finish();
                return true;
            }
            return false;
        });

        textTrackedCount = findViewById(R.id.textTrackedCount);
        textEmptyInventory = findViewById(R.id.textEmptyInventory);

        // Load saved items from SQLite; on a fresh install this stays empty until the user adds stock
        inventoryItems.clear();
        inventoryItems.addAll(dbHelper.getAllItems());

        RecyclerView recyclerView = findViewById(R.id.recyclerInventory);
        // Set up the 2-column grid layout for item cards
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new InventoryAdapter(inventoryItems, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAddItem = findViewById(R.id.fabAddItem);
        fabAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            itemDetailLauncher.launch(intent);
        });

        updateHeaderAndEmptyState();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    // Refresh the item counter and toggle the empty-state message
    private void updateHeaderAndEmptyState() {
        textTrackedCount.setText(getString(R.string.header_tracked_count, inventoryItems.size()));
        textEmptyInventory.setVisibility(inventoryItems.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onIncrement(int position) {
        InventoryItem item = inventoryItems.get(position);
        int updated = item.getQuantity() + 1;
        // Write the higher count to SQLite before updating the card
        if (dbHelper.updateItem(item.getId(), item.getName(), updated, item.getNotes())) {
            item.setQuantity(updated);
            adapter.notifyItemChanged(position);
        }
    }

    @Override
    public void onDecrement(int position) {
        InventoryItem item = inventoryItems.get(position);
        // Ignore minus taps when an item is already at zero
        if (item.getQuantity() == 0) {
            return;
        }
        int updated = item.getQuantity() - 1;
        if (dbHelper.updateItem(item.getId(), item.getName(), updated, item.getNotes())) {
            item.setQuantity(updated);
            adapter.notifyItemChanged(position);

            // Fire the zero-stock alert as soon as the count hits zero
            if (updated == 0) {
                handleZeroStockAlert(item);
            }
        }
    }

    // Ask for confirmation before deleting an item from SQLite
    @Override
    public void onDelete(int position) {
        InventoryItem item = inventoryItems.get(position);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(getString(R.string.delete_dialog_message, item.getName()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    if (position >= 0 && position < inventoryItems.size()) {
                        InventoryItem target = inventoryItems.get(position);
                        if (dbHelper.deleteItem(target.getId())) {
                            inventoryItems.remove(position);
                            adapter.notifyItemRemoved(position);
                            updateHeaderAndEmptyState();
                        }
                    }
                })
                .show();
    }

    // Pass the tapped item into ItemDetailActivity so fields open prefilled
    @Override
    public void onEdit(int position) {
        InventoryItem item = inventoryItems.get(position);
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra(ItemDetailActivity.EXTRA_POSITION, position);
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_NAME, item.getName());
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_QUANTITY, item.getQuantity());
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_NOTES, item.getNotes());
        itemDetailLauncher.launch(intent);
    }

    // Send a text if SMS permission is granted, otherwise show a toast so the app keeps working
    private void handleZeroStockAlert(InventoryItem item) {
        boolean smsSent = SmsAlertHelper.sendZeroStockSms(this, item.getName());
        String phone = SmsAlertHelper.getAlertPhone(this);

        String notice = smsSent
                ? getString(R.string.sms_sent_notice, phone, item.getName())
                : getString(R.string.sms_fallback_notice, item.getName());

        Toast.makeText(this, notice, Toast.LENGTH_LONG).show();
    }
}
