package com.example.core.model.dtos;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public record DailyWeatherDTO(String location,
                              String name,
                              ZonedDateTime time,
                              String sunriseTime,
                              String sunsetTime,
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
