package com.example.core.model.dtos;

public record HourlyPreview(
        int hour,
        double temperature,
        double precipitationProbability,
        double windSpeed,
        String weatherCodeDescription) {}
