package com.example.weather_report.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {
    @Autowired
    public WeatherMessageProducer weatherMessageProducer;

    private List<String> targetLocationList = new ArrayList<>();

    public void handleNewLocationList(List<String> newLocationList) {
        targetLocationList = newLocationList;
        weatherMessageProducer.sendWeatherMessage(targetLocationList);
        System.out.println("new target location list: " + targetLocationList);
    }
}
