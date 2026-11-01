package com.example.weather_displayer.model.calculateHelper;

import java.util.List;

public record CurrentHourScore(int hour,
                               int score,
                               String evaluation,
                               String reason,
                               CalculationBasis calculationBasis,
                               List<WeatherFieldDisplayObject> subScores,
                               String weatherCodeDescription) {
}
