package com.example.weather_report.controller;

import com.example.weather_report.service.WeatherService;
import com.example.weather_report.model.DailyWeatherResponse;
import com.example.weather_report.model.TimelineWeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/getDailyWeather")
    public DailyWeatherResponse getDailyWeather(@RequestHeader("city") String city) {
        System.out.println("/getDailyWeather is called");
        return weatherService.getDailyWeather(city);
    }

    @GetMapping("/getTimelineWeather")
    public TimelineWeatherResponse getTimelineWeather(@RequestHeader("city") String city) {
        System.out.println("/getTimelineWeather is called");
        return weatherService.getTimelineWeather(city);
    }
}
