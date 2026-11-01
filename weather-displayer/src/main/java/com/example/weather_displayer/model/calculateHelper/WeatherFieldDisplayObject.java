package com.example.weather_displayer.model.calculateHelper;

public record WeatherFieldDisplayObject(
        String name,
        double value,
        String unit,
        int score
) {
}
