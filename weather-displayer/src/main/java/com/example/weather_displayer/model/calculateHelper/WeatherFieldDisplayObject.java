package com.example.weather_displayer.model.calculateHelper;

public record WeatherFieldDisplayObject(
        WeatherField weatherField,
        String name,
        double value
) {
}
