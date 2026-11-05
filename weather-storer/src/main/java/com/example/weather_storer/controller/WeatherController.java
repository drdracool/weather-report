package com.example.weather_storer.controller;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.weather_storer.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class WeatherController {
    @Autowired
    private WeatherService weatherService;

    @GetMapping
    public List<DailyWeatherDTO> getDailyWeather(String location) {
        return weatherService.getLocationDailyWeather(location);
    }
}
