package com.example.weather_report;

import com.example.weather_report.model.WeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/getWeather")
    public WeatherResponse getWeather(@RequestHeader("city") String city) {
        return weatherService.getWeather(city);
    }
}
