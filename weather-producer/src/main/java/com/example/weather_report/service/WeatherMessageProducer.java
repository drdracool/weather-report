package com.example.weather_report.service;

import com.example.core.model.DailyWeatherAPIModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WeatherMessageProducer {
    @Autowired
    private KafkaTemplate<String, DailyWeatherAPIModel> kafkaTemplate;

    @Autowired
    private WeatherService weatherService;

    // cron = "0 */30 * * * *"
    @Scheduled(fixedDelay = 30000)
    public void sendDailyMessage() {
        for (var city : weatherService.getTargetCityList()) {
            DailyWeatherAPIModel daily = weatherService.getDailyWeather(city);
            kafkaTemplate.send("daily-weather", UUID.randomUUID().toString(), daily);
        }
    }
}
