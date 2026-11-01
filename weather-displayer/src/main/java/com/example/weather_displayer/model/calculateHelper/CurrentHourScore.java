package com.example.weather_displayer.model.calculateHelper;

import java.util.List;
import java.util.Map;

public record CurrentHourScore(int hour,
                               int score,
                               String evaluation,
                               String reason,
                               CalculationBasis calculationBasis,
                               Map<WeatherField, WeatherFieldDisplayObject> subScores,
                               String weatherCodeDescription) {
}
