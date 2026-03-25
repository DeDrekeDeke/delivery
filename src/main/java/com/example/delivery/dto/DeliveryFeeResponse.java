package com.example.delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response DTO returned by the delivery fee endpoint.
 * Contains the total fee and a breakdown of each fee component
 */
@Schema(description = "Calculated delivery fee result")
public record DeliveryFeeResponse(
    @Schema(description = "Total delivery fee in euros")
    double totalFee,

    @Schema(description = "Breakdown of fee components")
    double regionalBaseFee,
    double airTemperatureExtraFee,
    double windSpeedExtraFee,
    double weatherPhenomenonExtraFee
) {}
