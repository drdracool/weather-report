package com.example.weather_report.service;

import com.example.core.model.apiModels.WeatherAPIModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class WeatherApiService {
    @Value("${tomorrow.api.key}")
    private String apiKey;

    @Value("${tomorrow.forecast.api.url}")
    private String forecastApiUrl;

    public Optional<WeatherAPIModel> getDailyWeather(String location) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        try {
            ResponseEntity<WeatherAPIModel> response = restTemplate.exchange(forecastApiUrl, HttpMethod.GET, new HttpEntity<>(createGetRequestHeader()), new ParameterizedTypeReference<>() {
            }, location, apiKey);
            assert response.getBody() != null;
            return Optional.ofNullable(response.getBody());
        } catch (HttpStatusCodeException e) {
            return Optional.empty();
        }
    }

    private HttpHeaders createGetRequestHeader() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("accept-encoding", "deflate, gzip, br");
        headers.set("accept", "application/json");
        return headers;
    }
}
