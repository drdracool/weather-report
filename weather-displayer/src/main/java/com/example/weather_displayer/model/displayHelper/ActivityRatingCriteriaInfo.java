package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.calculateHelper.WeatherField;

import java.util.Map;

public record ActivityRatingCriteriaInfo(
        Double progressMarkerPosition,
        Map<WeatherField, Float> weightMap,
        String idealDescription
) {}

