package com.example.core.model.dtos;

import java.util.Date;

public record HourlyPreview(
        Date date,
        int hour,
        double temperature,
        double precipitationProbability,
        double windSpeed,
        String weatherCodeDescription
) {}
