package com.example.delivery.exception;

/**
 * Thrown when weather conditions make the requested vehicle type unsafe to use.
 */
public class ForbiddenVehicleException extends RuntimeException {
    public ForbiddenVehicleException(String message) {
        super(message);
    }
}
