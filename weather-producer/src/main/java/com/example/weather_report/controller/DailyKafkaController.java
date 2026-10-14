package com.example.weather_report.controller;

import com.example.weather_report.model.DailyList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dailyWeather")
public class DailyKafkaController {
    @Autowired
    private KafkaTemplate<String, DailyList> kafkaTemplate;

    @PostMapping("send")
    public ResponseEntity<String> sendMessage(@RequestBody DailyList message) {
        kafkaTemplate.send("daily-weather", UUID.randomUUID().toString(), message);
        return ResponseEntity.ok("Message sent");
    }

}
