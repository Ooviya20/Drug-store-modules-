package com.ssn.healthcare.inventory.exception;

public class BatchNotFoundException extends RuntimeException {

    public BatchNotFoundException(String message) {
        super(message);
    }
}