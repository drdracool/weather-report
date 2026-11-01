package com.example.weather_displayer.model.calculateHelper;

import java.util.Map;

public record CalculationBasis(
        int weatherCode, Map<WeatherField, Double> weatherFieldValueMap
) {
}
