package com.example.weather_report.service;

import com.example.core.model.LocationList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageConsumer {
    @Autowired
    private WeatherService weatherService;

    @KafkaListener(topics = "weather-subscription-event", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload LocationList locationList) {
        weatherService.handleNewLocationList(locationList.locations());
    }
}
