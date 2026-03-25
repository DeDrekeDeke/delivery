package com.example.delivery.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Request DTO carrying the input parameters for a delivery fee calculation.
 * Passed from the controller to the service layer.
 */
@Schema(description = "Parameters for calculating the delivery fee")
public record DeliveryFeeRequest (
    @Schema(
            description = "City of delivery",
            allowableValues = {"Tallinn", "Tartu", "Pärnu"},
            example = "Tartu"
    )
    String city,

    @Schema(
            description = "Vehicle type",
            allowableValues = {"Car", "Scooter", "Bike"},
            example = "Bike"
    )
    String vehicleType,

    @Schema(
            description = "Optional: calculate based on weather at this time",
            example = "2024-03-01T12:00:00",
            nullable = true
    )
    LocalDateTime dateTime
) {}
