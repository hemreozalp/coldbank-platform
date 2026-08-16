package com.coldchain.shipment.error;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}

