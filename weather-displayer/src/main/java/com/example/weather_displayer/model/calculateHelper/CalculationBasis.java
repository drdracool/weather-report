package com.example.weather_displayer.model.calculateHelper;

public record CalculationBasis(
        int weatherCode, double temp, double preci, double wind, int uv
) {
}
