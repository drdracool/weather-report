package com.example.weather_storer.service;

import com.example.core.model.LocationList;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class SubscriptionKafkaProducer {
    @Autowired private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired private ObjectMapper objectMapper;

    public void sendMessage(LocationList locationList) {
        System.out.println(
                "objectMapper.writeValueAsString(locationList): "
                        + objectMapper.writeValueAsString(locationList));
        kafkaTemplate.send(
                "weather-subscription-event",
                UUID.randomUUID().toString(),
                objectMapper.writeValueAsString(locationList));
    }
}
