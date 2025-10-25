package com.koorier.inventory.service;

import com.koorier.inventory.model.Product;
import com.koorier.inventory.model.exceptions.InsufficientStockException;
import com.koorier.inventory.model.exceptions.ProductNotFoundException;
import com.koorier.inventory.observer.StockObserver;
import com.koorier.inventory.persistance.CsvPersistence;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thread-safe warehouse service. All public operations handle exceptions gracefully.
 */
public class WarehouseService {
    private final String name;
    private final Map<String, Product> products = new HashMap<>();
    private final List<StockObserver> observers = new ArrayList<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public WarehouseService(String name) {
        this.name = name == null ? "Warehouse" : name;
    }

    public String getName() { return name; }

    public synchronized void addObserver(StockObserver obs) {
        try {
            if (obs != null) observers.add(obs);
        } catch (Exception e) {
            System.err.println("addObserver error: " + e.getMessage());
        }
    }

    public synchronized void removeObserver(StockObserver obs) {
        try { observers.remove(obs); } catch (Exception e) { System.err.println("removeObserver error: " + e.getMessage()); }
    }

    public void addProduct(Product p) {
        try {
            if (p == null) throw new IllegalArgumentException("product null");
            synchronized (this) { products.put(p.getId(), p); }
            System.out.println("Product added: " + p.getId());
        } catch (Exception e) {
            System.err.println("addProduct error: " + e.getMessage());
        }
    }

    public void receiveShipment(final String productId, final int qty) {
        executor.submit(() -> {
            try {
                if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
                Product p;
                synchronized (this) { p = products.get(productId); }
                if (p == null) throw new ProductNotFoundException("Product not found: " + productId);
                p.increase(qty);
                System.out.println("[" + name + "] Received " + qty + " of " + p.getName() + " (now " + p.getQuantity() + ")");
            } catch (ProductNotFoundException pnfe) {
                System.err.println("receiveShipment error: " + pnfe.getMessage());
            } catch (Exception e) {
                System.err.println("receiveShipment error: " + e.getMessage());
            }
        });
    }

    public void fulfillOrder(final String productId, final int qty) {
        executor.submit(() -> {
            try {
                if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
                Product p;
                synchronized (this) { p = products.get(productId); }
                if (p == null) throw new ProductNotFoundException("Product not found: " + productId);
                synchronized (p) {
                    if (p.getQuantity() < qty) throw new InsufficientStockException("Insufficient stock for " + productId);
                    p.decrease(qty);
                    System.out.println("[" + name + "] Fulfilled " + qty + " of " + p.getName() + " (now " + p.getQuantity() + ")");
                    if (p.getQuantity() < p.getReorderThreshold()) notifyLowStock(p);
                }
            } catch (ProductNotFoundException | InsufficientStockException ex) {
                System.err.println("fulfillOrder error: " + ex.getMessage());
            } catch (Exception e) {
                System.err.println("fulfillOrder error: " + e.getMessage());
            }
        });
    }

    private void notifyLowStock(Product p) {
        List<StockObserver> copy;
        synchronized (this) { copy = new ArrayList<>(observers); }
        for (StockObserver o : copy) {
            try { o.onLowStock(p, name); } catch (Exception e) { System.err.println("notify error: " + e.getMessage()); }
        }
    }

    public synchronized Collection<Product> listProducts() {
        return Collections.unmodifiableCollection(new ArrayList<>(products.values()));
    }

    public synchronized Map<String, Product> snapshotMap() {
        return new HashMap<>(products);
    }

    public synchronized void loadFromMap(Map<String, Product> map) {
        products.clear();
        if (map != null) products.putAll(map);
    }

    public void saveToFile(String path) {
        executor.submit(() -> {
            try { CsvPersistence.save(path, snapshotMap()); }
            catch (IOException e) { System.err.println("saveToFile error: " + e.getMessage()); }
        });
    }

    public void loadFromFile(String path) {
        executor.submit(() -> {
            try {
                Map<String, Product> loaded = CsvPersistence.load(path);
                loadFromMap(loaded);
                System.out.println("Loaded inventory from " + path);
            } catch (IOException e) {
                System.err.println("loadFromFile error: " + e.getMessage());
            }
        });
    }

    public void shutdown() {
        try {
            executor.shutdown();
        } catch (Exception e) {
            System.err.println("shutdown error: " + e.getMessage());
        }
    }
}

