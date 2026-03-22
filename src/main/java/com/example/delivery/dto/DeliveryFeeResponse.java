package com.example.delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;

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
