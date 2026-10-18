package com.example.weather_storer.service;

import com.example.core.model.DailyWeather;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class DailyMessageConsumer {
    @KafkaListener(topics = "daily-weather", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload DailyWeather message) {
        System.out.println("message received by weather storer: " + message.getLocation().getName());
    }
}
