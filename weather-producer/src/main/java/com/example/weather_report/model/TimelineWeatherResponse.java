package com.example.weather_report.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TimelineWeatherResponse {

}

class TimelineWeatherResponseData {
    List<TimelineWeatherResponseTimelines> timelines;
}

class TimelineWeatherResponseTimelines {
    List<Intervals> intervals;
}

class Intervals {
    String startTime;
    private double temperatureApparent;
    private double windSpeed;
    private double windGust;
    private double precipitationProbability;
    private double rainIntensity;
    private int uvIndex;
    private int weatherCode;
}
