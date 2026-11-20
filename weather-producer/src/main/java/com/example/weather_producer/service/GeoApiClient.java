package com.example.weather_producer.service;

import com.example.weather_producer.model.geoApiModels.GeoApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GeoApiClient {
    private final RestClient restClient;

    @Value("${geoapify.api.key}")
    private String geoApiKey;

    @Value("${geoapify.timezone.api.url}")
    private String geoApiUrl;

    public GeoApiClient() {
        this.restClient = RestClient.create();
    }

    public GeoApiResponse getTimeZone(double lat, double lon) {
        return restClient.get()
                .uri(geoApiUrl, lat, lon, geoApiKey)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        status -> status.value() != 200,
                        (request, response) -> {
                            throw new IllegalArgumentException(response.getStatusText());
                        }
                )
                .body(GeoApiResponse.class);
    }
}
