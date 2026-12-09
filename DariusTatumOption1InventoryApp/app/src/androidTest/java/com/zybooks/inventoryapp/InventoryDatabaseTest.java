package com.zybooks.inventoryapp;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

// Instrumented tests for SQLite account handling, inventory CRUD, and SMS phone settings.
@RunWith(AndroidJUnit4.class)
public class InventoryDatabaseTest {

    private Context context;
    private InventoryDatabaseHelper dbHelper;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("warehouse_inventory.db");
        dbHelper = new InventoryDatabaseHelper(context);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase("warehouse_inventory.db");
    }

    @Test
    public void freshDatabaseStartsEmpty() {
        assertTrue(dbHelper.getAllItems().isEmpty());
        assertFalse(dbHelper.userExists("staff1"));
    }

    @Test
    public void createUserAndAuthenticateWorks() {
        assertTrue(dbHelper.createUser("staff1", "pass1234"));
        assertTrue(dbHelper.userExists("staff1"));
        assertTrue(dbHelper.userExists("STAFF1"));

        // Duplicate username should fail
        assertFalse(dbHelper.createUser("staff1", "otherpass"));

        // Valid and invalid credentials
        assertTrue(dbHelper.authenticateUser("staff1", "pass1234"));
        assertFalse(dbHelper.authenticateUser("staff1", "wrongpass"));
        assertFalse(dbHelper.authenticateUser("unknown", "pass1234"));
    }

    @Test
    public void inventoryCrudPersistsAcrossReopen() {
        long firstId = dbHelper.insertItem("Packing Tape", 10, "Aisle 4");
        long secondId = dbHelper.insertItem("Gloves", 0, "Rack A");
        assertTrue(firstId > 0);
        assertTrue(secondId > 0);

        // Reopen helper to verify persistence across sessions
        dbHelper.close();
        dbHelper = new InventoryDatabaseHelper(context);

        List<InventoryItem> loaded = dbHelper.getAllItems();
        assertEquals(2, loaded.size());
        assertEquals("Gloves", loaded.get(0).getName());
        assertEquals(0, loaded.get(0).getQuantity());
        assertEquals("Packing Tape", loaded.get(1).getName());

        assertTrue(dbHelper.updateItem(firstId, "Packing Tape", 15, "Aisle 5"));
        loaded = dbHelper.getAllItems();
        assertEquals(15, loaded.get(1).getQuantity());
        assertEquals("Aisle 5", loaded.get(1).getNotes());

        assertTrue(dbHelper.deleteItem(secondId));
        loaded = dbHelper.getAllItems();
        assertEquals(1, loaded.size());
        assertEquals("Packing Tape", loaded.get(0).getName());
    }

    @Test
    public void smsPhonePreferencePersists() {
        SmsAlertHelper.saveAlertPhone(context, "555-0142");
        assertEquals("555-0142", SmsAlertHelper.getAlertPhone(context));
    }
}
