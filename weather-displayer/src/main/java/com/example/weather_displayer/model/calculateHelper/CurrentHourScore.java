package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.displayHelper.WeatherSubScoreValue;
import java.util.Map;
import org.springframework.web.util.UriComponentsBuilder;

public record CurrentHourScore(
        int hour,
        int score,
        String evaluation,
        String reason,
        Map<WeatherField, WeatherSubScoreValue> subScores,
        String weatherCodeDescription) {
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", currentSelection.getLocation())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", hour)
                .build()
                .toUriString();
    }
}
