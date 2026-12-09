package com.zybooks.inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

// Local SQLite helper for staff accounts and floor inventory records.
public class InventoryDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "warehouse_inventory.db";
    private static final int DATABASE_VERSION = 1;

    // Users table for login and new account creation
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD_HASH = "password_hash";

    // Inventory table for tracked warehouse items
    private static final String TABLE_INVENTORY = "inventory";
    private static final String COL_ITEM_ID = "_id";
    private static final String COL_ITEM_NAME = "name";
    private static final String COL_ITEM_QUANTITY = "quantity";
    private static final String COL_ITEM_NOTES = "notes";

    public InventoryDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Leave both tables empty on first install so the user creates their own login and stock items
        // Use COLLATE NOCASE on username so case differences do not create duplicate accounts
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL)";

        String createInventoryTable = "CREATE TABLE " + TABLE_INVENTORY + " ("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ITEM_NAME + " TEXT NOT NULL, "
                + COL_ITEM_QUANTITY + " INTEGER NOT NULL DEFAULT 0, "
                + COL_ITEM_NOTES + " TEXT)";

        db.execSQL(createUsersTable);
        db.execSQL(createInventoryTable);
    }

    // Reset tables if the schema version changes later
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVENTORY);
        onCreate(db);
    }

    // Check if an account already exists before registering a new one
    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = { COL_USER_ID };
        String selection = COL_USERNAME + " = ? COLLATE NOCASE";
        String[] selectionArgs = { username };

        try (Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    // Save a new user with a hashed password
    public boolean createUser(String username, String password) {
        if (userExists(username)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD_HASH, hashPassword(password));

        long insertedId = db.insert(TABLE_USERS, null, values);
        return insertedId != -1L;
    }

    // Verify entered credentials against what is stored in the users table
    public boolean authenticateUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = { COL_USER_ID };
        String selection = COL_USERNAME + " = ? COLLATE NOCASE AND " + COL_PASSWORD_HASH + " = ?";
        String[] selectionArgs = { username, hashPassword(password) };

        try (Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    // Insert a new item into the inventory table and return its row id
    public long insertItem(String name, int quantity, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_QUANTITY, Math.max(0, quantity));
        values.put(COL_ITEM_NOTES, notes == null ? "" : notes);

        return db.insert(TABLE_INVENTORY, null, values);
    }

    // Load all saved items with the newest entries shown first
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = { COL_ITEM_ID, COL_ITEM_NAME, COL_ITEM_QUANTITY, COL_ITEM_NOTES };

        // Try-with-resources ensures the cursor closes even if reading fails
        try (Cursor cursor = db.query(TABLE_INVENTORY, columns, null, null, null, null, COL_ITEM_ID + " DESC")) {
            int idIndex = cursor.getColumnIndexOrThrow(COL_ITEM_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(COL_ITEM_NAME);
            int qtyIndex = cursor.getColumnIndexOrThrow(COL_ITEM_QUANTITY);
            int notesIndex = cursor.getColumnIndexOrThrow(COL_ITEM_NOTES);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                String name = cursor.getString(nameIndex);
                int quantity = cursor.getInt(qtyIndex);
                String notes = cursor.getString(notesIndex);
                items.add(new InventoryItem(id, name, quantity, notes));
            }
        }
        return items;
    }

    // Update an existing item's name, quantity, or notes by row id
    public boolean updateItem(long id, String name, int quantity, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_QUANTITY, Math.max(0, quantity));
        values.put(COL_ITEM_NOTES, notes == null ? "" : notes);

        int rows = db.update(TABLE_INVENTORY, values, COL_ITEM_ID + " = ?", new String[] { String.valueOf(id) });
        return rows > 0;
    }

    // Delete an item from the database permanently
    public boolean deleteItem(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_INVENTORY, COL_ITEM_ID + " = ?", new String[] { String.valueOf(id) });
        return rows > 0;
    }

    // Hash passwords with SHA-256 so raw text passwords are not sitting in the database
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                String part = Integer.toHexString(0xff & b);
                if (part.length() == 1) {
                    hex.append('0');
                }
                hex.append(part);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is built into Android, so this fallback is just to satisfy the compiler
            return password;
        }
    }
}
