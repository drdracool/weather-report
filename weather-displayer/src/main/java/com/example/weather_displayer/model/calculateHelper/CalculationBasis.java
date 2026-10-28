package com.example.weather_displayer.model.calculateHelper;

public record CalculationBasis(
        int weatherCode, double tempValue, double preciValue, double windValue, int uvValue
) {
}
