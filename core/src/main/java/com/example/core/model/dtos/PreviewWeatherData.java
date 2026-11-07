package com.example.core.model.dtos;

import java.time.LocalDate;

public record PreviewWeatherData (
        String location,
        String name,
        RealTimePreview realTimePreview,
        HourlyPreview hourlyPreview,
        DailyPreview dailyPreview) {

}

record RealTimePreview(
        double temperature,
        double temperatureApparent,
        double precipitationProbability,
        double windSpeed,
        int humidity,
        int uvIndex,
        double visibility,
        double pressureSeaLevel,
        String weatherCodeDescription
) {}

record HourlyPreview(
        String hour,
        double temperature,
        double precipitationProbability,
        double windSpeed,
        String weatherCodeDescription
) {}

record DailyPreview(
        LocalDate day,
        double temperatureMax,
        double temperatureMin,
        double precipitationProbabilityMax,
        int uvIndexMax,
        String sunriseTime,
        String sunsetTime,
        String weatherCodeDescription
) {}

