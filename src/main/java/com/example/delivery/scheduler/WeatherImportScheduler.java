package com.example.delivery.scheduler;

import com.example.delivery.service.WeatherImportService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler responsible for triggering periodic weather data imports.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherImportScheduler {

    private final WeatherImportService weatherImportService;

    /**
     * Runs a weather import immediately when the application starts up.
     */
    @PostConstruct
    public void importOnStartup() {
        weatherImportService.importWeatherData();
    }

    /**
     * Triggers a weather import on the schedule defined by
     * the {@code weather.import.cron} configuration property.
     */
    @Scheduled(cron = "${weather.import.cron}")
    public void scheduleWeatherImport() {
        log.info("Scheduled weather import triggered");
        weatherImportService.importWeatherData();
    }
}
