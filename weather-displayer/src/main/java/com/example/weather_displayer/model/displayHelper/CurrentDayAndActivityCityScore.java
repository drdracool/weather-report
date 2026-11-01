package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;

public record CurrentDayAndActivityCityScore (
        String city,
        Integer score,
        String evaluation,
        boolean isSelected
){
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("city", city.toLowerCase(Locale.ROOT))
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }
}
