package com.example.core.model.dtos;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public record HourlyPreview(
        ZonedDateTime time,
        double temperature,
        double precipitationProbability,
        double windSpeed,
        String weatherCodeDescription
) {}
