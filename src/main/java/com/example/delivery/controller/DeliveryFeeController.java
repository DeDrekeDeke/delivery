package com.example.delivery.controller;

import com.example.delivery.dto.DeliveryFeeRequest;
import com.example.delivery.dto.DeliveryFeeResponse;
import com.example.delivery.exception.ForbiddenVehicleException;
import com.example.delivery.service.DeliveryFeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@Tag(name = "Delivery Fee", description = "Calculate courier delivery fees")
@RequiredArgsConstructor
@RequestMapping("/api/delivery-fee")
public class DeliveryFeeController {
    private final DeliveryFeeService deliveryFeeService;

    @Operation(
            summary = "Calculate delivery fee",
            description = "Returns the total delivery fee based on city, " +
                    "vehicle type, and current (or historical) weather.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Fee calculated"),
                    @ApiResponse(responseCode = "400",
                            description = "Invalid input or forbidden vehicle")
            }
    )
    @GetMapping
    public ResponseEntity<?> getDeliveryFee(
            @RequestParam String city,
            @RequestParam String vehicleType,
            @RequestParam(required = false) LocalDateTime dateTime
    ) {
        try {
            DeliveryFeeRequest request =
                    new DeliveryFeeRequest(city, vehicleType, dateTime);
            DeliveryFeeResponse response =
                    deliveryFeeService.calculateFee(request);
            return ResponseEntity.ok(response);

        } catch (ForbiddenVehicleException | IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
