package com.example.weather_report.service;

import com.example.weather_report.model.geoApiModels.GeoApiResponse;
import com.example.weather_report.model.forcastApiModels.WeatherAPIModel;
import com.example.weather_report.model.realtimeApiModels.RealtimeWeatherApiModel;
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
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class WeatherApiService {
    @Value("${tomorrow.api.key}")
    private String apiKey;

    @Value("${tomorrow.forecast.api.url}")
    private String forecastApiUrl;

    @Value("${tomorrow.realtime.api.url}")
    private String realtimeApiUrl;

    @Value("${geoapify.api.key}")
    private String geoApiKey;

    @Value("${geoapify.timezone.api.url}")
    private String geoApiUrl;

    public String getTimeZone(double lat, double lon) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        try {
    ;
            ResponseEntity<GeoApiResponse> response = restTemplate.exchange(geoApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<>() {
            }, lat, lon, geoApiKey);
            assert response.getBody() != null;
            return response.getBody().getTimezones().getFirst().getName();
        } catch (HttpStatusCodeException e) {
            throw new ResponseStatusException(BAD_REQUEST, "Can't find zone id");
        }
    }

    public WeatherAPIModel getDailyAndHourlyWeather(String location) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        try {
            ResponseEntity<WeatherAPIModel> response = restTemplate.exchange(forecastApiUrl, HttpMethod.GET, new HttpEntity<>(createGetRequestHeader()), new ParameterizedTypeReference<>() {
            }, location, apiKey);
            assert response.getBody() != null;
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            System.out.println(e);
           throw new ResponseStatusException(NOT_FOUND, "Location not found");
        }
    }

    public RealtimeWeatherApiModel getRealtimeWeather(String location) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        try {
            ResponseEntity<RealtimeWeatherApiModel> response = restTemplate.exchange(realtimeApiUrl, HttpMethod.GET, new HttpEntity<>(createGetRequestHeader()), new ParameterizedTypeReference<>() {
            }, location, apiKey);
            assert response.getBody() != null;
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            System.out.println(e);
            throw new ResponseStatusException(NOT_FOUND, "Location not found");
        }
    }

    private HttpHeaders createGetRequestHeader() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("accept-encoding", "deflate, gzip, br");
        headers.set("accept", "application/json");
        return headers;
    }
}
