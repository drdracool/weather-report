package com.example.core.model;

public record WeatherDTO(String city,
                         String name,
                         String time,
                         double temperatureApparentAvg,
                         double windSpeedAvg,
                         double windGustAvg,
                         double precipitationProbabilityAvg,
                         double rainIntensityAvg,
                         int uvIndexAvg,
                         int weatherCodeMax,
                         String sunriseTime,
                         String sunsetTime) {
}
