package com.example.core.model.dtos;

public record DailyPreview(
        String timeLabel,
        double temperatureMax,
        double temperatureMin,
        double precipitationProbabilityMax,
        int uvIndexMax,
        String sunriseTime,
        String sunsetTime,
        String weatherCodeDescription
) {}
