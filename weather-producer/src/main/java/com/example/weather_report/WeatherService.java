package com.example.weather_report;

import com.example.weather_report.model.DailyWeatherResponse;
import com.example.weather_report.model.RealtimeWeatherResponse;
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

    @Value("${tomorrow.realtime.api.url}")
    private String realTimeApiUrl;

    @Value("${tomorrow.daily.api.url}")
    private String dailyApiUrl;

    public RealtimeWeatherResponse getRealtimeWeather(String city) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<RealtimeWeatherResponse> response = restTemplate.exchange(realTimeApiUrl, HttpMethod.GET, createRequestEntity(), new ParameterizedTypeReference<>() {
        }, city, apiKey);
        return response.getBody();
    }

    public DailyWeatherResponse getDailyWeather(String city) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<DailyWeatherResponse> response = restTemplate.exchange(dailyApiUrl, HttpMethod.GET, createRequestEntity(), new ParameterizedTypeReference<>() {
        }, city, apiKey);
        return response.getBody();
    }

    private HttpEntity<Void> createRequestEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("accept-encoding", "deflate, gzip, br");
        headers.set("accept", "application/json");
        return new HttpEntity<>(headers);
    }
}
