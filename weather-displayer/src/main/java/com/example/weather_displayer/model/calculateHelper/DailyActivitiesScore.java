package com.example.weather_displayer.model.calculateHelper;

import com.example.weather_displayer.model.Activity;
import java.time.LocalDate;
import java.util.Map;

public class DailyActivitiesScore {
    LocalDate date;
    Map<Activity, ActivityScoreObject> activitiesScore;

    public DailyActivitiesScore(
            LocalDate date, Map<Activity, ActivityScoreObject> activitiesScore) {
        this.date = date;
        this.activitiesScore = activitiesScore;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Map<Activity, ActivityScoreObject> getActivitiesScore() {
        return activitiesScore;
    }

    public void setActivitiesScore(Map<Activity, ActivityScoreObject> activitiesScore) {
        this.activitiesScore = activitiesScore;
    }
}
