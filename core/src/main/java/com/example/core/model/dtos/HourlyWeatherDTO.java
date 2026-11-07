package com.example.core.model.dtos;

import java.time.LocalDate;

public record HourlyWeatherDTO (String location,
                                String name,
                                LocalDate localDate,
                                int hour,
                                double temperature,
                                double temperatureApparent,
                                double precipitationProbability,
                                double windSpeed,
                                double rainIntensity,
                                double windGust,
                                int uvIndex,
                                int weatherCode,
                                String weatherCodeDescription){
}
