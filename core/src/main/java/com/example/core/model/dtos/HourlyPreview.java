package com.example.core.model.dtos;

import java.time.LocalDateTime;

public record HourlyPreview(
        String time,
        double temperature,
        double precipitationProbability,
        double windSpeed,
        String weatherCodeDescription
) {}
