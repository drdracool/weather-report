package com.example.weather_displayer.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CityFiveDayScore {
    String city;
    String name;
    HashMap<LocalDate, Map<Activity, ActivityScoreObject>> dailyActivitiesScore;

    public CityFiveDayScore(String city, String name, HashMap<LocalDate, Map<Activity, ActivityScoreObject>> dailyActivitiesScore) {
        this.city = city;
        this.name = name;
        this.dailyActivitiesScore = dailyActivitiesScore;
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

    public HashMap<LocalDate, Map<Activity, ActivityScoreObject>> getDailyActivitiesScore() {
        return dailyActivitiesScore;
    }

    public void setDailyActivitiesScore(HashMap<LocalDate, Map<Activity, ActivityScoreObject>> dailyActivitiesScore) {
        this.dailyActivitiesScore = dailyActivitiesScore;
    }
}

