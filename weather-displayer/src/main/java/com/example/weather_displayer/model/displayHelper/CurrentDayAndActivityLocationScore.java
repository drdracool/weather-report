package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;

public record CurrentDayAndActivityLocationScore (
        String location,
        Integer score,
        String evaluation,
        boolean isSelected
){
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", location.toLowerCase(Locale.ROOT))
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }
}
