package com.example.weather_report.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {
    @Autowired
    public WeatherMessageProducer weatherMessageProducer;

    private List<String> targetCityList = new ArrayList<>();

    public void handleNewCityList(List<String> newCityList) {
        targetCityList = newCityList;
        weatherMessageProducer.sendWeatherMessage(targetCityList);
        System.out.println("new target city list: " + targetCityList);
    }
}
