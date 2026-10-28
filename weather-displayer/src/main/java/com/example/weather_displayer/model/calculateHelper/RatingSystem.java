package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.Activity;

import java.util.Map;

public class RatingSystem {
    Map<Activity, ActivityRatingCriteria> activities;

    public Map<Activity, ActivityRatingCriteria> getActivities() {
        return activities;
    }

    public void setActivities(Map<Activity, ActivityRatingCriteria> activities) {
        this.activities = activities;
    }
}