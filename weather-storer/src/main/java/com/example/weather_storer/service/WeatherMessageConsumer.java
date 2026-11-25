package com.example.weather_storer.service;

import com.example.core.model.dtos.WeatherKafkaMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class WeatherMessageConsumer {
    @Autowired private WeatherService weatherService;

    @Autowired private ObjectMapper objectMapper;

    @RetryableTopic(attempts = "1", dltStrategy = DltStrategy.FAIL_ON_ERROR)
    @KafkaListener(topics = "location-weather", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload String message) {
        System.out.println("message received by weather storer");
        try {
            WeatherKafkaMessage weatherKafkaMessage =
                    objectMapper.readValue(message, WeatherKafkaMessage.class);
            weatherService.upsertWeather(weatherKafkaMessage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
