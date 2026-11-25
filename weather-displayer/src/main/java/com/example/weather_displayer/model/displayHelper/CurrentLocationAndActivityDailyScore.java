package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import org.springframework.web.util.UriComponentsBuilder;

public record CurrentLocationAndActivityDailyScore(
        Integer index, String dateShort, Integer score, String evaluation, boolean isSelected) {
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", currentSelection.getLocation())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", index)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build()
                .toUriString();
    }
}
