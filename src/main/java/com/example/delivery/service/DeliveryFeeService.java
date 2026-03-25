package com.example.delivery.service;

import com.example.delivery.dto.DeliveryFeeRequest;
import com.example.delivery.dto.DeliveryFeeResponse;
import com.example.delivery.exception.ForbiddenVehicleException;
import com.example.delivery.model.WeatherObservation;
import com.example.delivery.repository.WeatherObservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * Core business logic service for calculating delivery fees.
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class DeliveryFeeService {
    private final WeatherObservationRepository weatherRepository;

    private static final Map<String, String> CITY_TO_STATION = Map.of(
            "tallinn", "Tallinn-Harku",
            "tartu",   "Tartu-Tõravere",
            "pärnu",   "Pärnu"
    );

    private static final Map<String, Double> BASE_FEES = Map.of(
            "tallinn:car",    4.0,
            "tallinn:scooter",3.5,
            "tallinn:bike",   3.0,
            "tartu:car",      3.5,
            "tartu:scooter",  3.0,
            "tartu:bike",     2.5,
            "pärnu:car",      3.0,
            "pärnu:scooter",  2.5,
            "pärnu:bike",     2.0
    );


    /**
     * Calculates the total delivery fee for the given request.
     *
     * @param request contains city, vehicle type, and an optional dateTime
     * @return a DeliveryFeeResponse with the total fee and per-component breakdown
     * @throws IllegalArgumentException if the city or vehicle type is unrecognised or no weather data is available
     * @throws ForbiddenVehicleException if current weather conditions prohibit the requested vehicle type
     */
    public DeliveryFeeResponse calculateFee(DeliveryFeeRequest request) {
        String city = request.city().toLowerCase();
        String vehicle = request.vehicleType().toLowerCase();
        String station = CITY_TO_STATION.get(city);

        if (station == null) {
            throw new IllegalArgumentException("Unknown city: " + request.city());
        }

        String feeKey = city + ":" + vehicle;
        Double rbf = BASE_FEES.get(feeKey);
        if (rbf == null) {
            throw new IllegalArgumentException("Unknown vehicle type: " + request.vehicleType());
        }

        WeatherObservation obs = findObservation(station, request.dateTime())
                .orElseThrow(() -> new IllegalArgumentException((
                        "No weather data available for " + station
                        )));

        double atef = calculateAirTempFee(obs.getAirTemperature(), vehicle);
        double wsef = calculateWindSpeedFee(obs.getWindSpeed(), vehicle);
        double wpef = calculatePhenomenonFee(obs.getWeatherPhenomenon(), vehicle);

        return new DeliveryFeeResponse(
                rbf + atef + wsef + wpef,
                rbf, atef, wsef, wpef
        );
    }

    /**
     * Retrieves the appropriate weather observation for the given station.
     * If dateTime is provided, returns the most recent observation at or before
     * that time; otherwise returns the latest available observation.
     *
     * @param stationName
     * @param dateTime optional upper-bound timestamp
     * @return an Optional containing the matching observation, or empty
     */
    private Optional<WeatherObservation> findObservation(
            String stationName, LocalDateTime dateTime) {
        if (dateTime != null) {
            return weatherRepository
                    .findTopByStationNameAndTimestampLessThanEqualOrderByTimestampDesc(
                            stationName, dateTime
                    );
        }
        return weatherRepository
                .findTopByStationNameOrderByTimestampDesc(stationName);
    }

    /**
     * Calculates the Air Temperature Extra Fee (ATEF).
     * Only applies to scooter and bike vehicles.
     * @param temp
     * @param vehicle
     * @return the extra fee amount in euros
     */
    private double calculateAirTempFee(Double temp, String vehicle) {
        if (temp == null) return 0.0;
        if (!vehicle.equals("scooter") && !vehicle.equals("bike")) return 0.0;

        if (temp < -10) return 1.0;
        if (temp < 0)   return 0.5;
        return 0.0;
    }

    /**
     * Calculates the Wind Speed Extra Fee (WSEF).
     * Only applies to bike vehicles.
     * @param wind
     * @param vehicle
     * @return the extra fee amount in euros
     * @throws ForbiddenVehicleException if wind speed exceeds 20 m/s and vehicle is bike
     */
    private double calculateWindSpeedFee(Double wind, String vehicle) {
        if (wind == null) return 0.0;
        if (!vehicle.equals("bike")) return 0.0;

        if (wind > 20) {
            throw new ForbiddenVehicleException(
                    "Usage of selected vehicle type is forbidden"
            );
        }
        if (wind >= 10) return 0.5;
        return 0.0;
    }

    /**
     * Calculates the Weather Phenomenon Extra Fee (WPEF).
     * Only applies to scooter and bike vehicles.
     * @param phenomenon weather phenomenon description or null
     * @param vehicle
     * @return the extra fee amount in euros
     * @throws ForbiddenVehicleException if the phenomenon is glaze, hail, or thunder
     */
    private double calculatePhenomenonFee(String phenomenon, String vehicle) {
        if (phenomenon == null || phenomenon.isBlank()) return 0.0;
        if (!vehicle.equals("scooter") && !vehicle.equals("bike")) return 0.0;

        String lower = phenomenon.toLowerCase();

        if (lower.contains("glaze")
                || lower.contains("hail")
                || lower.contains("thunder")) {
            throw new ForbiddenVehicleException(
                    "Usage of selected vehicle type is forbidden"
            );
        }
        if (lower.contains("snow") || lower.contains("sleet")) return 1.0;
        if (lower.contains("rain")) return 0.5;

        return 0.0;
    }

}
