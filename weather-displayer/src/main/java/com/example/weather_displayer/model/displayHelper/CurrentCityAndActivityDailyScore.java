package com.example.weather_displayer.model.displayHelper;

import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import org.springframework.web.util.UriComponentsBuilder;

public record CurrentCityAndActivityDailyScore(
        Integer index, String dateShort, Integer score, String evaluation, boolean isSelected
) {
    public String url(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("city", currentSelection.getCity())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", index)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }
}
