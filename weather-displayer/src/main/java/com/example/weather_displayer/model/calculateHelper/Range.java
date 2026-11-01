package com.example.weather_displayer.model.calculateHelper;

public record Range(double min, double max) {
    public boolean contains(double value) {
        return value >= min && value < max;
    }
}
