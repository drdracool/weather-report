package com.example.weather_report.service;

import com.example.weather_report.model.SubscriptionKafkaMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class MessageConsumer {
    @Autowired
    private WeatherService weatherService;

    @KafkaListener(topics = "weather-subscription-event", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload SubscriptionKafkaMessage message) {
        System.out.println("message: " + message.subscriptionRequest() + " " + message.city());
        weatherService.handleSubscriptionRequest(message);
    }
}
