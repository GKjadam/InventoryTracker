package com.koorier.inventory.observer;

import com.koorier.inventory.model.Product;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class AlertService implements StockObserver {
    private final String logFilePath;

    public AlertService(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    @Override
    public synchronized void onLowStock(Product p, String warehouseName) {
        try {
            String msg = String.format("[%s] Low stock for %s (id=%s) in %s - only %d left!",
                    LocalDateTime.now(), p.getName(), p.getId(), warehouseName, p.getQuantity());
            System.out.println(msg);
            if (logFilePath != null && !logFilePath.isEmpty()) {
                try (PrintWriter out = new PrintWriter(new FileWriter(logFilePath, true))) {
                    out.println(msg);
                } catch (Exception e) {
                    System.err.println("AlertService: failed to write to log: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("AlertService exception: " + e.getMessage());
        }
    }
}

