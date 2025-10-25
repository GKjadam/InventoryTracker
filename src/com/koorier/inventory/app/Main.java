package com.koorier.inventory.app;

import com.koorier.inventory.controller.InventoryController;
import com.koorier.inventory.observer.AlertService;
import com.koorier.inventory.service.WarehouseService;
import com.koorier.inventory.view.ConsoleView;

/**
 * Entry point. Simple, interactive console application.
 */
public class Main {
    public static void main(String[] args) {
        try {
            WarehouseService warehouse = new WarehouseService("Central-Warehouse");
            warehouse.addObserver(new AlertService("alerts.log"));

            InventoryController controller = new InventoryController(warehouse);

            // Preload product for demonstration
            controller.addProduct("P1001", "Laptop", 0, 5);

            // demo: receive and fulfill (runs in background threads)
            controller.receiveShipment("P1001", 10);
            controller.fulfillOrder("P1001", 6); // will trigger low-stock alert

            // Start interactive console for dynamic behavior
            ConsoleView view = new ConsoleView(controller);
            view.start();

            // Graceful shutdown
            controller.shutdown();
            System.out.println("Application exited.");
        } catch (Exception e) {
            System.err.println("Fatal main error: " + e.getMessage());
        }
    }
}
