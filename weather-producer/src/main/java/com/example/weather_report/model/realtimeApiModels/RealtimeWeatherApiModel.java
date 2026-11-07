package com.example.weather_report.model.realtimeApiModels;

import com.example.weather_report.model.Location;

public class RealtimeWeatherApiModel {
    RealTimeData data;
    Location location;
}

class RealTimeData {
    String time;
    RealTimeValue values;
}

class RealTimeValue {
    private double temperature;
    private double temperatureApparent;
    private double precipitationProbability;
    private double windSpeed;
    private int humidity;
    private int uvIndex;
    private double visibility;
    private double pressureSeaLevel;
    private int weatherCode;
}













