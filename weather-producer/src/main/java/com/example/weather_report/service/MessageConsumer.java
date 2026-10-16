package com.example.weather_report.service;

import com.example.core.model.DailyList;
import com.example.core.model.DailyWeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MessageConsumer {
    @Autowired
    private DailyKafkaProducer dailyKafkaProducer;

    @Autowired
    private WeatherService weatherService;

    @KafkaListener(topics = "daily-weather-request", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String message) {
        System.out.println("received message: " + message);
        DailyList dailyApiResponse = weatherService.getDailyWeather(message);
        dailyKafkaProducer.sendMessage(dailyApiResponse);
    }
}
