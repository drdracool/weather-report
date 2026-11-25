package com.example.weather_displayer.model.calculateHelper;

import java.util.List;

public class LocationAllDaysScores {
    String location;
    String name;
    List<DailyActivitiesScore> dailyActivitiesScores;

    public LocationAllDaysScores(
            String location, String name, List<DailyActivitiesScore> dailyActivitiesScores) {
        this.location = location;
        this.name = name;
        this.dailyActivitiesScores = dailyActivitiesScores;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<DailyActivitiesScore> getDailyActivitiesScores() {
        return dailyActivitiesScores;
    }

    public void setDailyActivitiesScores(List<DailyActivitiesScore> dailyActivitiesScores) {
        this.dailyActivitiesScores = dailyActivitiesScores;
    }
}
