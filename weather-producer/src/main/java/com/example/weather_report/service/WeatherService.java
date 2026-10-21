package com.example.weather_report.service;

import com.example.core.model.DailyWeatherAPIModel;
import com.example.core.model.SubscriptionKafkaMessage;
import com.example.core.model.SubscriptionRequest;
import com.example.weather_report.model.TimelineWeatherResponse;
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
    @Value("${tomorrow.api.key}")
    private String apiKey;

    @Value("${tomorrow.daily.api.url}")
    private String dailyApiUrl;

    @Value("${tomorrow.timeline.api.url}")
    private String timelineApiUrl;

    private final List<String> targetCityList = new ArrayList<>();

    public void handleSubscriptionRequest(SubscriptionKafkaMessage subscriptionKafkaMessage) {
        SubscriptionRequest subscriptionRequest = SubscriptionRequest.valueOf(subscriptionKafkaMessage.subscriptionRequest());
        switch (subscriptionRequest) {
            case ADD:
                targetCityList.add(subscriptionKafkaMessage.city());
                break;
            case REMOVE:
                targetCityList.removeIf(city -> city.equals(subscriptionKafkaMessage.city()));
                break;
        }
    }

    public DailyWeatherAPIModel getDailyWeather(String city) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<DailyWeatherAPIModel> response = restTemplate.exchange(dailyApiUrl, HttpMethod.GET, new HttpEntity<>(createGetRequestHeader()), new ParameterizedTypeReference<>() {
        }, city, apiKey);
        assert response.getBody() != null;
        return response.getBody();
    }

    public TimelineWeatherResponse getTimelineWeather(String city) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = createGetRequestHeader();
        headers.set("content-type", "application/json");
        HttpEntity<RequestData> entity = new HttpEntity<>(createRealtimeWeatherRequestBody(city), headers);
        System.out.println(entity);
        ResponseEntity<TimelineWeatherResponse> response = restTemplate.exchange(timelineApiUrl, HttpMethod.POST, entity, new ParameterizedTypeReference<>() {
        }, apiKey);
        return response.getBody();
    }

    private HttpHeaders createGetRequestHeader() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("accept-encoding", "deflate, gzip, br");
        headers.set("accept", "application/json");
        return headers;
    }

    record RequestData(String location, List<String> fields, String endTime) {}

    private RequestData createRealtimeWeatherRequestBody(String city) {
        List<String> fields = new ArrayList<>();
        fields.add("temperatureApparent");
        fields.add("windSpeed");
        fields.add("windGust");
        fields.add("precipitationProbability");
        fields.add("rainIntensity");
        fields.add("uvIndex");
        fields.add("weatherCode");
        String endTime = "nowPlus5d";

        return new RequestData(city, fields, endTime);
    }

    public List<String> getTargetCityList() {
        System.out.println("get target city list is called. Current list size: " + targetCityList.size());
        return targetCityList;
    }

}
