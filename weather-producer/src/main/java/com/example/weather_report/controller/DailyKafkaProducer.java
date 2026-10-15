package com.example.weather_report.controller;

import com.example.weather_report.model.DailyList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DailyKafkaProducer {
    @Autowired
    private KafkaTemplate<String, DailyList> kafkaTemplate;

    public void sendMessage(DailyList message) {
        kafkaTemplate.send("daily-weather-response", UUID.randomUUID().toString(), message);
    }
}
