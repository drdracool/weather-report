package com.example.core.model.dtos;

public record HourlyWeatherDTO (String location,
                                String name,
                                String localDate,
                                int hour,
                                double temperatureApparent,
                                double precipitationProbability,
                                double windSpeed,
                                double rainIntensity,
                                double windGust,
                                int uvIndex,
                                int weatherCode){
}
