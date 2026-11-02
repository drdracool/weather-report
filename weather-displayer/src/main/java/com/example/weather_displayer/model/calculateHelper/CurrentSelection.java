package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.Activity;
import org.springframework.web.util.UriComponentsBuilder;

public class CurrentSelection {
    String city;
    Activity activity;
    Integer currentDay;
    Integer currentHour;

    public CurrentSelection() {
    }

    public CurrentSelection(String city, Activity activity, Integer currentDay, Integer currentHour) {
        this.city = city;
        this.activity = activity;
        this.currentDay = currentDay;
        this.currentHour = currentHour;
    }

    public String plus1DayUrl(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("city", currentSelection.getCity())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentDay + 1)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }

    public String minus1DayUrl(CurrentSelection currentSelection) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("city", currentSelection.getCity())
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentDay - 1)
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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
