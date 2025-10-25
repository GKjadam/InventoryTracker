package com.koorier.inventory.observer;

import com.koorier.inventory.model.Product;

public interface StockObserver {
    void onLowStock(Product p, String warehouseName);
}

