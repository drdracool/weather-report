package com.example.weather_storer.service;

import com.example.core.model.apiModels.WeatherAPIModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class WeatherMessageConsumer {
    @Autowired
    private WeatherService weatherService;

    @KafkaListener(topics = "location-weather", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload WeatherAPIModel message,
                       @Header(KafkaHeaders.RECEIVED_KEY) String key) {
        System.out.println("message received by weather storer: " + message.getLocation().getName());
        System.out.println("key: " + key);
        weatherService.upsertWeather(key, message);
    }
}
