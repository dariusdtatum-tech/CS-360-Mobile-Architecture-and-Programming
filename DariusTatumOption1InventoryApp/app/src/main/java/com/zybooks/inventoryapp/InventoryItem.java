package com.zybooks.inventoryapp;

// Model for one warehouse item row stored in SQLite and shown on the grid.
public class InventoryItem {
    private long id;
    private String name;
    private int quantity;
    private String notes;

    public InventoryItem(long id, String name, int quantity, String notes) {
        this.id = id;
        this.name = name;
        // Clamp stock at zero and normalize null notes so cards never crash on empty text
        this.quantity = Math.max(0, quantity);
        this.notes = notes == null ? "" : notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    // Keep quantities from dropping below zero
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public String getNotes() {
        return notes;
    }

    // Store an empty string instead of null when no aisle note is entered
    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
