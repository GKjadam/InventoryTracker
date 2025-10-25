package com.koorier.inventory.model.exceptions;

public class InsufficientStockException extends Exception {
    public InsufficientStockException(String msg) { super(msg); }
}
