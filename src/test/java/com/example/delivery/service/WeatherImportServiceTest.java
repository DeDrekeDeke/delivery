package com.example.delivery.service;

import com.example.delivery.model.WeatherObservation;
import com.example.delivery.repository.WeatherObservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherImportServiceTest {

    @Mock
    private WeatherObservationRepository weatherRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private WeatherImportService weatherImportService;

    private static final String SAMPLE_XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <observations timestamp="1711101600">
                <station>
                    <name>Tallinn-Harku</name>
                    <wmocode>26038</wmocode>
                    <airtemperature>4.0</airtemperature>
                    <windspeed>3.0</windspeed>
                    <phenomenon>Clear</phenomenon>
                </station>
                <station>
                    <name>Tartu-Tõravere</name>
                    <wmocode>26242</wmocode>
                    <airtemperature>2.0</airtemperature>
                    <windspeed>1.5</windspeed>
                    <phenomenon>Clear</phenomenon>
                </station>
                <station>
                    <name>Pärnu</name>
                    <wmocode>41803</wmocode>
                    <airtemperature>1.4</airtemperature>
                    <windspeed>1.8</windspeed>
                    <phenomenon>Clear</phenomenon>
                </station>
            </observations>
            """;

    private static final String MALFORMED_XML = """
        <?xml version="1.0" encoding="UTF-8"?>
        <observations timestamp="1711101600">
            <station>
                <name>Tallinn-Harku</name>
                <wmocode>invalid</wmocode>
                <airtemperature>notanumber</airtemperature>
                <windspeed>alsonotanumber</windspeed>
                <phenomenon>Clear</phenomenon>
            </station>
        </observations>
        """;

    @Test
    void importWeatherData_malformedNumbers_stillSavesWithNulls() {
        when(restTemplate.getForObject(any(String.class), eq(String.class)))
                .thenReturn(MALFORMED_XML);

        weatherImportService.importWeatherData();

        // Still saves the station, just with null numeric fields
        verify(weatherRepository, times(1)).save(any(WeatherObservation.class));
    }

    @Test
    void importWeatherData_savesAllThreeStations() {
        when(restTemplate.getForObject(any(String.class), eq(String.class)))
                .thenReturn(SAMPLE_XML);

        weatherImportService.importWeatherData();

        verify(weatherRepository, times(3)).save(any(WeatherObservation.class));
    }

    @Test
    void importWeatherData_nullResponse_doesNotSave() {
        when(restTemplate.getForObject(any(String.class), eq(String.class)))
                .thenReturn(null);

        weatherImportService.importWeatherData();

        verify(weatherRepository, never()).save(any());
    }

    @Test
    void importWeatherData_apiThrowsException_doesNotCrash() {
        when(restTemplate.getForObject(any(String.class), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        // Should not throw
        assertDoesNotThrow(() -> weatherImportService.importWeatherData());
        verify(weatherRepository, never()).save(any());
    }
}