package com.example.weather_report.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MessageConsumer {
    @KafkaListener(topics = "daily-weather-request", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String message) {
        System.out.println(message);
    }
}
