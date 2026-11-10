package com.example.weather_report;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_report.model.forcastApiModels.WeatherAPIModel;
import com.example.weather_report.service.WeatherApiService;
import com.example.weather_report.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class WeatherController {
    @Autowired
    private WeatherService weatherService;

    @GetMapping("/getWeatherForecast")
    public WeatherAPIModel getWeatherForecast(@RequestHeader("location") String location) {
        return weatherService.getDailyAndHourlyWeather(location);
    }

    @GetMapping("/getWeatherPreview")
    public PreviewWeatherData getWeatherPreview(@RequestHeader("location") String location) {
        return weatherService.getWeatherPreview(location);
    }

    @GetMapping("/getInitialWeatherData")
    public WeatherKafkaMessage getInitialWeatherData(@RequestHeader("location") String location, @RequestHeader("zoneId") String zoneId) {
        System.out.println("controller zoneId: " + zoneId);
        return weatherService.getInitialWeatherData(location, zoneId);
    }
}
