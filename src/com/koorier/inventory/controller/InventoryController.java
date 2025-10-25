package com.koorier.inventory.controller;



import com.koorier.inventory.model.Product;
import com.koorier.inventory.model.exceptions.InsufficientStockException;
import com.koorier.inventory.model.exceptions.ProductNotFoundException;
import com.koorier.inventory.service.WarehouseService;

import java.util.Collection;

public class InventoryController {
    private final WarehouseService warehouse;

    public InventoryController(WarehouseService warehouse) {
        this.warehouse = warehouse;
    }

    public void addProduct(String id, String name, int qty, int threshold) {
        try {
            Product p = new Product(id, name, qty, threshold);
            warehouse.addProduct(p);
        } catch (Exception e) {
            System.err.println("Controller addProduct error: " + e.getMessage());
        }
    }

    public void receiveShipment(String id, int qty) {
        warehouse.receiveShipment(id, qty);
    }

    public void fulfillOrder(String id, int qty) {
        warehouse.fulfillOrder(id, qty);
    }

    public Collection<Product> listProducts() {
        return warehouse.listProducts();
    }

    public void save(String path) { warehouse.saveToFile(path); }
    public void load(String path) { warehouse.loadFromFile(path); }

    public void shutdown() { warehouse.shutdown(); }
}

