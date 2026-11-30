package edu.yeditepe.comp301.vehicle.exception;

public class InventoryServiceUnavailableException extends RuntimeException {
    public InventoryServiceUnavailableException(String message, Throwable cause) {
        super(message , cause);
    }
}
