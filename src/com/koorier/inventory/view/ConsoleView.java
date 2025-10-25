package com.koorier.inventory.view;

import com.koorier.inventory.controller.InventoryController;
import com.koorier.inventory.model.Product;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ConsoleView {
    private final InventoryController controller;
    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public ConsoleView(InventoryController c) { this.controller = c; }

    public void start() {
        try {
            boolean running = true;
            while (running) {
                showMenu();
                String opt = reader.readLine();
                if (opt == null) break;
                switch (opt.trim()) {
                    case "1": addProduct(); break;
                    case "2": receiveShipment(); break;
                    case "3": fulfillOrder(); break;
                    case "4": listProducts(); break;
                    case "5": save(); break;
                    case "6": load(); break;
                    case "7": running = false; break;
                    default: System.out.println("Unknown option"); break;
                }
            }
        } catch (Exception e) {
            System.err.println("ConsoleView start error: " + e.getMessage());
        } finally {
            controller.shutdown();
        }
    }

    private void showMenu() {
        System.out.println("\n1) Add product\n2) Receive shipment\n3) Fulfill order\n4) List products\n5) Save inventory\n6) Load inventory\n7) Exit");
        System.out.print("Choice: ");
    }

    private void addProduct() {
        try {
            System.out.print("id: "); String id = reader.readLine();
            System.out.print("name: "); String name = reader.readLine();
            System.out.print("qty: "); int qty = Integer.parseInt(reader.readLine());
            System.out.print("threshold: "); int thr = Integer.parseInt(reader.readLine());
            controller.addProduct(id, name, qty, thr);
        } catch (Exception e) {
            System.err.println("addProduct error: " + e.getMessage());
        }
    }

    private void receiveShipment() {
        try {
            System.out.print("product id: "); String id = reader.readLine();
            System.out.print("qty: "); int qty = Integer.parseInt(reader.readLine());
            controller.receiveShipment(id, qty);
        } catch (Exception e) {
            System.err.println("receiveShipment error: " + e.getMessage());
        }
    }

    private void fulfillOrder() {
        try {
            System.out.print("product id: "); String id = reader.readLine();
            System.out.print("qty: "); int qty = Integer.parseInt(reader.readLine());
            controller.fulfillOrder(id, qty);
        } catch (Exception e) {
            System.err.println("fulfillOrder error: " + e.getMessage());
        }
    }

    private void listProducts() {
        try {
            for (Product p : controller.listProducts()) System.out.println(p);
        } catch (Exception e) {
            System.err.println("listProducts error: " + e.getMessage());
        }
    }

    private void save() {
        try {
            System.out.print("file path (e.g. inventory.csv): "); String p = reader.readLine();
            controller.save(p);
            System.out.println("Save scheduled (runs in background).");
        } catch (Exception e) { System.err.println("save error: " + e.getMessage()); }
    }

    private void load() {
        try {
            System.out.print("file path (e.g. inventory.csv): "); String p = reader.readLine();
            controller.load(p);
            System.out.println("Load scheduled (runs in background).");
        } catch (Exception e) { System.err.println("load error: " + e.getMessage()); }
    }
}

