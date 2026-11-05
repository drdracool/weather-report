package com.example.weather_report.service;

import com.example.core.model.apiModels.WeatherAPIModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class WeatherMessageProducer {
    @Autowired
    private KafkaTemplate<String, WeatherAPIModel> kafkaTemplate;

    @Autowired
    private WeatherApiService weatherApiService;

    // cron = "0 */30 * * * *"
    public void sendWeatherMessage(List<String> locations) {
        for (var location : locations) {
            WeatherAPIModel weather = weatherApiService.getDailyWeather(location).orElse(new WeatherAPIModel());
            kafkaTemplate.send("location-weather", location + "|" + UUID.randomUUID(), weather);
        }
    }
}
