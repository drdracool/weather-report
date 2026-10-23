package com.example.weather_displayer;

import com.example.weather_displayer.model.RatingSystem;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;


@Service
public class WeatherCalculationService {
    private final ResourceLoader resourceLoader;

    RatingSystem ratingSystem;

    public WeatherCalculationService(ResourceLoader resourceLoader) throws IOException {
        this.resourceLoader = resourceLoader;
        ObjectMapper objectMapper = new ObjectMapper();
        ratingSystem = objectMapper.readValue(resourceLoader.getResource("classpath:weather-rating-system.json").getFile(), RatingSystem.class);
        System.out.println(ratingSystem);
    }

}
