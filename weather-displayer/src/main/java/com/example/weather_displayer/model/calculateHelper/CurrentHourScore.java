package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.displayHelper.WeatherSubScoreValue;

import java.util.Map;

public record CurrentHourScore(int hour,
                               int score,
                               String evaluation,
                               String reason,
                               Map<WeatherField, WeatherSubScoreValue> subScores,
                               String weatherCodeDescription) {
}
