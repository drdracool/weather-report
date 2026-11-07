package com.example.weather_report;

import com.example.weather_report.model.forcastApiModels.WeatherAPIModel;
import com.example.weather_report.service.WeatherApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class WeatherController {
    @Autowired
    private WeatherApiService weatherApiService;

    @GetMapping("/getWeatherForecast")
    public WeatherAPIModel getWeatherForecast(@RequestHeader("location") String location) {
        return weatherApiService.getDailyAndHourlyWeather(location);
    }
}
