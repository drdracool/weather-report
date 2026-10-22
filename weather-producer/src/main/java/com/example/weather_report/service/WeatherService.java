package com.example.weather_report.service;

import com.example.core.model.DailyWeatherAPIModel;
import com.example.core.model.SubscriptionKafkaMessage;
import com.example.core.model.SubscriptionRequest;
import com.example.weather_report.model.TimelineWeatherResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {
    @Autowired
    public WeatherMessageProducer weatherMessageProducer;

    private List<String> targetCityList = new ArrayList<>();

    public void handleNewCityList(List<String> newCityList) {
        targetCityList = newCityList;
        weatherMessageProducer.sendDailyMessage(targetCityList);
        System.out.println("new target city list: " + targetCityList);
    }

    record RequestData(String location, List<String> fields, String endTime) {}


    public List<String> getTargetCityList() {
        System.out.println("get target city list is called. Current list size: " + targetCityList.size());
        return targetCityList;
    }

}
