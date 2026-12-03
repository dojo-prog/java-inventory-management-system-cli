package com.doj0.exception;

public class StockMovementNotFoundException extends RuntimeException {

    public StockMovementNotFoundException() {
        super("Stock movement not found");
    }

    public StockMovementNotFoundException(String message) {
        super(message);
    }
}
