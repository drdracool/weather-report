package com.example.weather_storer.service;

import com.example.core.model.dtos.WeatherKafkaMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.listener.ListenerUtils;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class WeatherMessageConsumer {
    @Autowired
    private WeatherService weatherService;

    @KafkaListener(topics = "location-weather", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload WeatherKafkaMessage message) {
        System.out.println("message received by weather storer: " + message.location());
        weatherService.upsertWeather(message);
    }
}
