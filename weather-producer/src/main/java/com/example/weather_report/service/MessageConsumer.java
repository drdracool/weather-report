package com.example.weather_report.service;

import com.example.core.model.LocationList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class MessageConsumer {
    @Autowired
    private WeatherService weatherService;

    @Autowired
    private ObjectMapper objectMapper;

    @RetryableTopic(attempts = "1", dltStrategy = DltStrategy.FAIL_ON_ERROR)
    @KafkaListener(topics = "weather-subscription-event", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload String message) {
        System.out.println("message received by weather producer");
        try {
            LocationList locationListMessage = objectMapper.readValue(message, LocationList.class);
            weatherService.handleNewLocationList(locationListMessage.locations());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
