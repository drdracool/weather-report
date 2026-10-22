package com.example.weather_storer.service;

import com.example.core.model.CityList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SubscriptionKafkaProducer {
    @Autowired
    private KafkaTemplate<String, CityList> kafkaTemplate;

    public void sendMessage(CityList message) {
        kafkaTemplate.send("weather-subscription-event", UUID.randomUUID().toString(), message);
    }
}
