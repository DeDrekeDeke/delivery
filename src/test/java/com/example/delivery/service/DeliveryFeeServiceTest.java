package com.example.delivery.service;

import com.example.delivery.dto.DeliveryFeeRequest;
import com.example.delivery.dto.DeliveryFeeResponse;
import com.example.delivery.exception.ForbiddenVehicleException;
import com.example.delivery.model.WeatherObservation;
import com.example.delivery.repository.WeatherObservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeliveryFeeServiceTest {

    @Mock
    private WeatherObservationRepository weatherRepository;

    @InjectMocks
    private DeliveryFeeService deliveryFeeService;

    private WeatherObservation tartuObservation;
    private WeatherObservation tallinnObservation;
    private WeatherObservation parnuObservation;

    @BeforeEach
    void setUp() {
        tartuObservation = new WeatherObservation();
        tartuObservation.setStationName("Tartu-Tõravere");
        tartuObservation.setAirTemperature(5.0);
        tartuObservation.setWindSpeed(5.0);
        tartuObservation.setWeatherPhenomenon("Clear");

        tallinnObservation = new WeatherObservation();
        tallinnObservation.setStationName("Tallinn-Harku");
        tallinnObservation.setAirTemperature(5.0);
        tallinnObservation.setWindSpeed(5.0);
        tallinnObservation.setWeatherPhenomenon("Clear");

        parnuObservation = new WeatherObservation();
        parnuObservation.setStationName("Pärnu");
        parnuObservation.setAirTemperature(5.0);
        parnuObservation.setWindSpeed(5.0);
        parnuObservation.setWeatherPhenomenon("Clear");
    }

    // -------------------------------------------------------------------------
    // Regional Base Fee tests
    // -------------------------------------------------------------------------

    @Test
    void tallinnCar_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tallinn-Harku"))
                .thenReturn(Optional.of(tallinnObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tallinn", "Car", null)
        );

        assertEquals(4.0, result.totalFee());
        assertEquals(4.0, result.regionalBaseFee());
    }

    @Test
    void tallinnScooter_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tallinn-Harku"))
                .thenReturn(Optional.of(tallinnObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tallinn", "Scooter", null)
        );

        assertEquals(3.5, result.totalFee());
    }

    @Test
    void tallinnBike_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tallinn-Harku"))
                .thenReturn(Optional.of(tallinnObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tallinn", "Bike", null)
        );

        assertEquals(3.0, result.totalFee());
    }

    @Test
    void tartuCar_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Car", null)
        );

        assertEquals(3.5, result.totalFee());
    }

    @Test
    void tartuScooter_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Scooter", null)
        );

        assertEquals(3.0, result.totalFee());
    }

    @Test
    void tartuBike_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(2.5, result.totalFee());
    }

    @Test
    void parnuCar_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Pärnu"))
                .thenReturn(Optional.of(parnuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Pärnu", "Car", null)
        );

        assertEquals(3.0, result.totalFee());
    }

    @Test
    void parnuScooter_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Pärnu"))
                .thenReturn(Optional.of(parnuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Pärnu", "Scooter", null)
        );

        assertEquals(2.5, result.totalFee());
    }

    @Test
    void parnuBike_returnsCorrectBaseFee() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Pärnu"))
                .thenReturn(Optional.of(parnuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Pärnu", "Bike", null)
        );

        assertEquals(2.0, result.totalFee());
    }

    // -------------------------------------------------------------------------
    // Air temperature extra fee tests (ATEF)
    // -------------------------------------------------------------------------

    @Test
    void bikeWithTempBelow10_addsOneEuroATEF() {
        tartuObservation.setAirTemperature(-15.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(1.0, result.airTemperatureExtraFee());
        assertEquals(3.5, result.totalFee()); // 2.5 + 1.0
    }

    @Test
    void scooterWithTempBetweenMinus10AndZero_addsHalfEuroATEF() {
        tartuObservation.setAirTemperature(-5.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Scooter", null)
        );

        assertEquals(0.5, result.airTemperatureExtraFee());
        assertEquals(3.5, result.totalFee()); // 3.0 + 0.5
    }

    @Test
    void carWithVeryLowTemp_noATEF() {
        tartuObservation.setAirTemperature(-20.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Car", null)
        );

        assertEquals(0.0, result.airTemperatureExtraFee());
        assertEquals(3.5, result.totalFee());
    }

    @Test
    void bikeWithTempAboveZero_noATEF() {
        tartuObservation.setAirTemperature(5.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(0.0, result.airTemperatureExtraFee());
    }

    // -------------------------------------------------------------------------
    // Wind speed extra fee tests (WSEF)
    // -------------------------------------------------------------------------

    @Test
    void bikeWithWindBetween10And20_addsHalfEuroWSEF() {
        tartuObservation.setWindSpeed(15.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(0.5, result.windSpeedExtraFee());
        assertEquals(3.0, result.totalFee()); // 2.5 + 0.5
    }

    @Test
    void bikeWithWindAbove20_throwsForbiddenVehicleException() {
        tartuObservation.setWindSpeed(25.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        assertThrows(ForbiddenVehicleException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Bike", null)
                )
        );
    }

    @Test
    void scooterWithHighWind_noWSEF() {
        tartuObservation.setWindSpeed(25.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        // Scooter is not affected by wind speed rules
        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Scooter", null)
        );

        assertEquals(0.0, result.windSpeedExtraFee());
    }

    @Test
    void bikeWithWindBelow10_noWSEF() {
        tartuObservation.setWindSpeed(5.0);
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(0.0, result.windSpeedExtraFee());
    }

    // -------------------------------------------------------------------------
    // Weather phenomenon extra fee tests (WPEF)
    // -------------------------------------------------------------------------

    @Test
    void bikeWithSnow_addsOneEuroWPEF() {
        tartuObservation.setWeatherPhenomenon("Light snow shower");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(1.0, result.weatherPhenomenonExtraFee());
    }

    @Test
    void scooterWithSleet_addsOneEuroWPEF() {
        tartuObservation.setWeatherPhenomenon("Sleet");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Scooter", null)
        );

        assertEquals(1.0, result.weatherPhenomenonExtraFee());
    }

    @Test
    void bikeWithRain_addsHalfEuroWPEF() {
        tartuObservation.setWeatherPhenomenon("Light rain");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(0.5, result.weatherPhenomenonExtraFee());
    }

    @Test
    void bikeWithGlaze_throwsForbiddenVehicleException() {
        tartuObservation.setWeatherPhenomenon("Glaze");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        assertThrows(ForbiddenVehicleException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Bike", null)
                )
        );
    }

    @Test
    void scooterWithHail_throwsForbiddenVehicleException() {
        tartuObservation.setWeatherPhenomenon("Hail");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        assertThrows(ForbiddenVehicleException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Scooter", null)
                )
        );
    }

    @Test
    void bikeWithThunder_throwsForbiddenVehicleException() {
        tartuObservation.setWeatherPhenomenon("Thunder");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        assertThrows(ForbiddenVehicleException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Bike", null)
                )
        );
    }

    @Test
    void carWithBadWeather_noWPEF() {
        tartuObservation.setWeatherPhenomenon("Thunder");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        // Car is not affected by weather phenomenon rules
        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Car", null)
        );

        assertEquals(0.0, result.weatherPhenomenonExtraFee());
    }

    // -------------------------------------------------------------------------
    // Full example from task spec
    // -------------------------------------------------------------------------

    @Test
    void tartuBike_fullExampleFromSpec() {
        tartuObservation.setAirTemperature(-2.1);
        tartuObservation.setWindSpeed(4.7);
        tartuObservation.setWeatherPhenomenon("Light snow shower");
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", null)
        );

        assertEquals(2.5, result.regionalBaseFee());
        assertEquals(0.5, result.airTemperatureExtraFee());
        assertEquals(0.0, result.windSpeedExtraFee());
        assertEquals(1.0, result.weatherPhenomenonExtraFee());
        assertEquals(4.0, result.totalFee());
    }

    // -------------------------------------------------------------------------
    // DateTime / historical lookup tests
    // -------------------------------------------------------------------------

    @Test
    void withDateTime_usesHistoricalObservation() {
        LocalDateTime queryTime = LocalDateTime.of(2026, 3, 22, 18, 53, 11);
        tartuObservation.setAirTemperature(-2.1);
        tartuObservation.setWeatherPhenomenon("Light snow shower");

        when(weatherRepository
                .findTopByStationNameAndTimestampLessThanEqualOrderByTimestampDesc(
                        eq("Tartu-Tõravere"), eq(queryTime)
                ))
                .thenReturn(Optional.of(tartuObservation));

        DeliveryFeeResponse result = deliveryFeeService.calculateFee(
                new DeliveryFeeRequest("Tartu", "Bike", queryTime)
        );

        assertEquals(4.0, result.totalFee());
    }

    // -------------------------------------------------------------------------
    // Error handling tests
    // -------------------------------------------------------------------------

    @Test
    void unknownCity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Helsinki", "Bike", null)
                )
        );
    }

    @Test
    void unknownVehicleType_throwsIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Helicopter", null)
                )
        );
    }

    @Test
    void noWeatherData_throwsIllegalArgumentException() {
        when(weatherRepository.findTopByStationNameOrderByTimestampDesc("Tartu-Tõravere"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                deliveryFeeService.calculateFee(
                        new DeliveryFeeRequest("Tartu", "Bike", null)
                )
        );
    }
}