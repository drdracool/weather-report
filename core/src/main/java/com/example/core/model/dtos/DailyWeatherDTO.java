package com.example.core.model.dtos;

import java.time.LocalDate;

public record DailyWeatherDTO(String location,
                              String name,
                              LocalDate day,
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
