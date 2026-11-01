package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.displayHelper.WeatherSubScoreValue;

import java.util.List;
import java.util.Map;

public record ActivityScoreObject (Integer score,
        Map<WeatherField, WeatherSubScoreValue> subScore,
        List<String> reasons) {
}
