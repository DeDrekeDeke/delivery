package com.example.delivery.repository;

import com.example.delivery.model.WeatherObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Spring Data JPA repository for WeatherObservation entities.
 */
public interface WeatherObservationRepository extends JpaRepository<WeatherObservation, Long> {

    /**
     * Retrieves the most recent observation for a given station.
     * Used when no historical dateTime is specified in the fee request.
     *
     * @param stationName
     * @return the latest WeatherObservation, or empty if none exists
     */
    Optional<WeatherObservation> findTopByStationNameOrderByTimestampDesc(
            String stationName
    );

    /**
     * Retrieves the most recent observation for a given station
     * that is at or before the specified dateTime.
     *
     * @param stationName
     * @param dateTime the upper bound timestamp (inclusive)
     * @return the closest WeatherObservation at or before dateTime, or empty if none exists
     */
    Optional<WeatherObservation> findTopByStationNameAndTimestampLessThanEqualOrderByTimestampDesc(
            String stationName,
            LocalDateTime dateTime
    );
}