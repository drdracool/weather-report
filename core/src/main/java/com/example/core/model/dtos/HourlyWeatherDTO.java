package com.example.core.model.dtos;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public record HourlyWeatherDTO (String location,
                                String name,
                                ZonedDateTime time,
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
