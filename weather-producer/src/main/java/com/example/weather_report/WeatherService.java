package com.example.weather_report;

import com.example.weather_report.model.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {
    @Value("${tomorrow.api.key}")
    private String apiKey;

    @Value("${tomorrow.api.url}")
    private String apiUrl;

    public WeatherResponse getWeather(String city) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("accept-encoding", "deflate, gzip, br");
        headers.set("accept", "application/json");
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<WeatherResponse> response = restTemplate.exchange(apiUrl, HttpMethod.GET, requestEntity, new ParameterizedTypeReference<>() {
        }, city, apiKey);
        return response.getBody();
    }

}
