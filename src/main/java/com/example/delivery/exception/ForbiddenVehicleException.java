package com.example.delivery.exception;

public class ForbiddenVehicleException extends RuntimeException {
    public ForbiddenVehicleException(String message) {
        super(message);
    }
}
