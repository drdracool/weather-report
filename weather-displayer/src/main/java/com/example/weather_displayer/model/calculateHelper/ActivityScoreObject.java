package com.example.weather_displayer.model.calculateHelper;

import java.util.List;
import java.util.Map;

public record ActivityScoreObject (Integer score,
        Map<WeatherField, WeatherFieldDisplayObject> subScore,
        List<String> reasons) {
}
