package com.example.core.model.dtos;

public record RealtimePreview(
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
