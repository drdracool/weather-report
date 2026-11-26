package com.example.weather_storer.service;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.core.model.dtos.WeatherKafkaMessage;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProducerApiClient {
    private final RestClient restClient;

    public ProducerApiClient() {
        this.restClient =
                RestClient.builder()
                        .requestFactory(new HttpComponentsClientHttpRequestFactory())
                        .build();
    }

    public WeatherKafkaMessage getInitialWeatherData(String location, String zoneId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("location", location);
        headers.set("zoneId", zoneId);
        try {
            ResponseEntity<WeatherKafkaMessage> response =
                    restClient
                            .get()
                            .uri("http://localhost:8080/getInitialWeatherData")
                            .header("location", location)
                            .header("zoneId", zoneId)
                            .retrieve()
                            .toEntity(WeatherKafkaMessage.class);
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            System.out.println(e);
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Failed to get initial data");
        }
    }

    public PreviewWeatherData getWeatherPreview(String location) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("location", location);
        try {
            ResponseEntity<PreviewWeatherData> response =
                    restClient
                            .get()
                            .uri("http://localhost:8080/getWeatherPreview")
                            .header("location", location)
                            .retrieve()
                            .toEntity(PreviewWeatherData.class);
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            System.out.println(e);
            throw new ResponseStatusException(NOT_FOUND, "Location not found");
        }
    }
}
