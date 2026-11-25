package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.Activity;
import java.util.Map;

public class RatingSystem {
    Map<Activity, ActivityRatingCriteria> activities;
    Map<Integer, String> weatherCode;

    public Map<Activity, ActivityRatingCriteria> getActivities() {
        return activities;
    }

    public void setActivities(Map<Activity, ActivityRatingCriteria> activities) {
        this.activities = activities;
    }

    public Map<Integer, String> getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(Map<Integer, String> weatherCode) {
        this.weatherCode = weatherCode;
    }
}
