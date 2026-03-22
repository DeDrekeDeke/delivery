package com.example.delivery.repository;

import com.example.delivery.model.WeatherObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface WeatherObservationRepository extends JpaRepository<WeatherObservation, Long> {

    Optional<WeatherObservation> findTopByStationNameOrderByTimestampDesc(
            String stationName
    );

    Optional<WeatherObservation>
    findTopByStationNameAndTimestampLessThanEqualOrderByTimestampDesc(
            String stationName,
            LocalDateTime dateTime
    );
}