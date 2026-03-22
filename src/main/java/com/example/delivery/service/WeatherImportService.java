package com.example.delivery.service;

import com.example.delivery.model.WeatherObservation;
import com.example.delivery.repository.WeatherObservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherImportService {
    private static final String WEATHER_URL = "https://www.ilmateenistus.ee/ilma_andmed/xml/observations.php";
    private static final List<String> TRACKED_STATIONS = List.of(
            "Tallinn-Harku",
            "Tartu-Tõravere",
            "Pärnu"
    );


    private final WeatherObservationRepository weatherRepository;
    private final RestTemplate restTemplate;

    public void importWeatherData() {
        log.info("Starting weather data import...");

        try
        {
            String xml = restTemplate.getForObject(WEATHER_URL, String.class);

            if (xml == null ||  xml.isEmpty())
            {
                log.info("No weather data found");
                return;
            }

            DocumentBuilder builder =
                    DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document document = builder.parse(
                    new ByteArrayInputStream(xml.getBytes())
            );

            String timestampAttr = document.getDocumentElement()
                    .getAttribute("timestamp");
            LocalDateTime observationTime = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(Long.parseLong(timestampAttr)),
                    ZoneOffset.UTC
            );

            NodeList stations = document.getElementsByTagName("station");

            for (int i = 0; i < stations.getLength(); i++) {
                Element station = (Element) stations.item(i);
                String name = getTagValue(station, "name");

                if (!TRACKED_STATIONS.contains(name)) {continue; }

                WeatherObservation observation = new WeatherObservation();
                observation.setStationName(name);
                observation.setWmoCode(parseIntSafe(getTagValue(station, "wmocode")));
                observation.setAirTemperature(parseDoubleSafe(getTagValue(station, "airtemperature")));
                observation.setWindSpeed(parseDoubleSafe(getTagValue(station, "windspeed")));
                observation.setWeatherPhenomenon(getTagValue(station, "phenomenon"));
                observation.setTimestamp(observationTime);
                weatherRepository.save(observation);
                log.info("Weather data imported succesfully for station {}", name);
            }
        } catch (Exception e) {
            log.error("Weather data import failed", e);
        }
    }

    private String getTagValue(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) return null;
        return nodes.item(0).getTextContent().trim();
    }

    private Integer parseIntSafe(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDoubleSafe(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
