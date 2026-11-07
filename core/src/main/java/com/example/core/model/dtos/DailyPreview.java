package com.example.core.model.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DailyPreview(
        String time,
        double temperatureMax,
        double temperatureMin,
        double precipitationProbabilityMax,
        int uvIndexMax,
        String sunriseTime,
        String sunsetTime,
        String weatherCodeDescription
) {}
