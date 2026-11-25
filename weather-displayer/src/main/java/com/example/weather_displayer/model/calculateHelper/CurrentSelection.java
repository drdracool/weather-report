package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.Activity;
import org.springframework.web.util.UriComponentsBuilder;

public class CurrentSelection {
    String location;
    Activity activity;
    Integer currentDay;
    Integer currentHour;

    public CurrentSelection() {}

    public CurrentSelection(
            String location, Activity activity, Integer currentDay, Integer currentHour) {
        this.location = location;
        this.activity = activity;
        this.currentDay = currentDay;
        this.currentHour = currentHour;
    }

    public String plus1DayUrl(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", currentSelection.getLocation())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentDay + 1)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build()
                .toUriString();
    }

    public String minus1DayUrl(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", currentSelection.getLocation())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentDay - 1)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build()
                .toUriString();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public Integer getCurrentDay() {
        return currentDay;
    }

    public void setCurrentDay(Integer currentDay) {
        this.currentDay = currentDay;
    }

    public Integer getCurrentHour() {
        return currentHour;
    }

    public void setCurrentHour(Integer currentHour) {
        this.currentHour = currentHour;
    }
}
