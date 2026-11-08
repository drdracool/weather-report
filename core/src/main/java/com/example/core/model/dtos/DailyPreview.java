package com.example.core.model.dtos;

import java.time.ZonedDateTime;

public record DailyPreview(
        ZonedDateTime time,
        double temperatureMax,
        double temperatureMin,
        double precipitationProbabilityMax,
        int uvIndexMax,
        ZonedDateTime sunriseTime,
        ZonedDateTime sunsetTime,
        String weatherCodeDescription
) {}
