package com.example.core.model.dtos;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public record DailyWeatherDTO(String location,
                              String name,
                              LocalDate time,
                              double temperatureMax,
                              double temperatureMin,
                              double temperatureApparentAvg,
                              double windSpeedMax,
                              double windGustMax,
                              double precipitationProbabilityMax,
                              double rainIntensityMax,
                              int uvIndexMax,
                              int weatherCodeMax,
                              String weatherCodeDescription) {
}
