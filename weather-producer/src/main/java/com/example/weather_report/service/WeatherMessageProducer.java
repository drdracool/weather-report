package com.example.weather_report.service;

import com.example.core.model.DailyWeatherAPIModel;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class WeatherMessageProducer {
    @Autowired
    private KafkaTemplate<String, DailyWeatherAPIModel> kafkaTemplate;

    @Autowired
    private WeatherApiService weatherApiService;

    // cron = "0 */30 * * * *"
    public void sendDailyMessage(List<String> cities) {
        for (var city : cities) {
            DailyWeatherAPIModel daily = weatherApiService.getDailyWeather(city);
            kafkaTemplate.send("daily-weather", city + "|" + UUID.randomUUID(), daily);
        }
    }
}
