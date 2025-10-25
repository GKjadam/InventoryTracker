package com.koorier.inventory.model;

import java.io.Serializable;

public class Product implements Serializable {
    private final String id;
    private final String name;
    private int quantity;
    private final int reorderThreshold;

    public Product(String id, String name, int quantity, int reorderThreshold) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("id required");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("name required");
        if (quantity < 0) throw new IllegalArgumentException("quantity cannot be negative");
        if (reorderThreshold < 0) throw new IllegalArgumentException("threshold cannot be negative");
        this.id = id.trim();
        this.name = name.trim();
        this.quantity = quantity;
        this.reorderThreshold = reorderThreshold;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public synchronized int getQuantity() { return quantity; }
    public int getReorderThreshold() { return reorderThreshold; }

    public synchronized void increase(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("increase amount must be positive");
        quantity += amount;
    }

    public synchronized void decrease(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("decrease amount must be positive");
        if (quantity < amount) throw new IllegalArgumentException("insufficient quantity");
        quantity -= amount;
    }

    @Override
    public synchronized String toString() {
        return String.format("Product{id='%s', name='%s', qty=%d, threshold=%d}", id, name, quantity, reorderThreshold);
    }
}

