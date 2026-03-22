package com.example.delivery.controller;

import com.example.delivery.dto.DeliveryFeeResponse;
import com.example.delivery.exception.ForbiddenVehicleException;
import com.example.delivery.service.DeliveryFeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeliveryFeeController.class)
class DeliveryFeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeliveryFeeService deliveryFeeService;

    @Test
    void validRequest_returns200() throws Exception {
        when(deliveryFeeService.calculateFee(any()))
                .thenReturn(new DeliveryFeeResponse(4.0, 2.5, 0.5, 0.0, 1.0));

        mockMvc.perform(get("/api/delivery-fee")
                        .param("city", "Tartu")
                        .param("vehicleType", "Bike"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFee").value(4.0));
    }

    @Test
    void forbiddenVehicle_returns400() throws Exception {
        when(deliveryFeeService.calculateFee(any()))
                .thenThrow(new ForbiddenVehicleException(
                        "Usage of selected vehicle type is forbidden"
                ));

        mockMvc.perform(get("/api/delivery-fee")
                        .param("city", "Tartu")
                        .param("vehicleType", "Bike"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Usage of selected vehicle type is forbidden"));
    }

    @Test
    void invalidCity_returns400() throws Exception {
        when(deliveryFeeService.calculateFee(any()))
                .thenThrow(new IllegalArgumentException("Unknown city: Helsinki"));

        mockMvc.perform(get("/api/delivery-fee")
                        .param("city", "Helsinki")
                        .param("vehicleType", "Bike"))
                .andExpect(status().isBadRequest());
    }
}