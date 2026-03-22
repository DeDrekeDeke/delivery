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
            "tallinn:scooter", 3.5,
            "tallinn:bike",   3.0,
            "tartu:car",      3.5,
            "tartu:scooter",  3.0,
            "tartu:bike",     2.5,
            "pärnu:car",      3.0,
            "pärnu:scooter",  2.5,
            "pärnu:bike",     2.0
    );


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

    private double calculateAirTempFee(Double temp, String vehicle) {
        if (temp == null) return 0.0;
        if (!vehicle.equals("scooter") && !vehicle.equals("bike")) return 0.0;

        if (temp < -10) return 1.0;
        if (temp < 0)   return 0.5;
        return 0.0;
    }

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
