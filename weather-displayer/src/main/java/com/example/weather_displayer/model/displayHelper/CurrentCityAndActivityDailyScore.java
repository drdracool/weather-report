package com.example.weather_displayer.model.displayHelper;

public record CurrentCityAndActivityDailyScore(
        String dateShort, Integer score, String evaluation, boolean isSelected
) {
}
