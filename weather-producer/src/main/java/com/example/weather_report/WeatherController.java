package com.example.weather_report;

import com.example.weather_report.model.DailyWeatherResponse;
import com.example.weather_report.model.RealtimeWeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/getRealtimeWeather")
    public RealtimeWeatherResponse getRealtimeWeather(@RequestHeader("city") String city) {
        return weatherService.getRealtimeWeather(city);
    }

    @GetMapping("/getDailyWeather")
    public DailyWeatherResponse getDailyWeather(@RequestHeader("city") String city) {
        System.out.println("/getDailyWeather is called");
        return weatherService.getDailyWeather(city);
    }
}
