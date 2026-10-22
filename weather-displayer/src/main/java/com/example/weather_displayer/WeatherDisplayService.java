package com.example.weather_displayer;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class WeatherDisplayService {

    public List<String> getCityList() {
        System.out.println("trying to get the city list");
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<List<String>> response = restTemplate.exchange("http://localhost:8081/cities", HttpMethod.GET, null, new ParameterizedTypeReference<List<String>>() {
        });
        return response.getBody();
    }
}
