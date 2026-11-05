package com.example.weather_report;

import com.example.core.model.apiModels.WeatherAPIModel;
import com.example.weather_report.service.WeatherApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class WeatherController {
    @Autowired
    private WeatherApiService weatherApiService;

    @GetMapping("/searchLocation")
    public Optional<WeatherAPIModel> searchLocation(@RequestHeader("location") String location) {
        return weatherApiService.getDailyWeather(location);
    }
}
