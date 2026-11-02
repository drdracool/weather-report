package com.example.weather_displayer.model.calculateHelper;

import java.util.List;

public class CityAllDaysScores {
    String city;
    String name;
    List<DailyActivitiesScore> dailyActivitiesScores;

    public CityAllDaysScores(String city, String name, List<DailyActivitiesScore> dailyActivitiesScores) {
        this.city = city;
        this.name = name;
        this.dailyActivitiesScores = dailyActivitiesScores;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

