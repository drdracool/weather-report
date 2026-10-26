package com.example.core.model.dtos;

public record DailyWeatherDTO(String city,
                              String name,
                              String time,
                              double temperatureApparentAvg,
                              double windSpeedMax,
                              double windGustMax,
                              double precipitationProbabilityMax,
                              double rainIntensityMax,
                              int uvIndexMax,
                              int weatherCodeMax) {
}
