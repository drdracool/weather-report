package com.example.weather_storer.controller;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.weather_storer.service.WeatherService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WeatherController {
    @Autowired private WeatherService weatherService;

    @GetMapping
    public List<DailyWeatherDTO> getDailyWeather(String location) {
        return weatherService.getLocationDailyWeather(location);
    }
}
