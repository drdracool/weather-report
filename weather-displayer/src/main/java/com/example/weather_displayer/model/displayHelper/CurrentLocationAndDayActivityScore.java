package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import org.springframework.web.util.UriComponentsBuilder;

public record CurrentLocationAndDayActivityScore(String activity,
                                             Integer score,
                                             String evaluation, boolean isSelected
) {
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", currentSelection.getLocation())
                .queryParam("activity", Activity.valueOf(activity))
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }
}

