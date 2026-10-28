package com.example.weather_displayer.model.displayHelper;

public record CurrentDayAndActivityCityScore (
        String city,
        Integer score,
        String evaluation,
        boolean isSelected
){
}
