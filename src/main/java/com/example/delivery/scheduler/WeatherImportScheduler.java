package com.example.delivery.scheduler;

import com.example.delivery.service.WeatherImportService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherImportScheduler {

    private final WeatherImportService weatherImportService;

    @PostConstruct
    public void importOnStartup() {
        weatherImportService.importWeatherData();
    }

    @Scheduled(cron = "${weather.import.cron}")

    public void scheduleWeatherImport() {
        log.info("Scheduled weather import triggered");
        weatherImportService.importWeatherData();
    }
}
