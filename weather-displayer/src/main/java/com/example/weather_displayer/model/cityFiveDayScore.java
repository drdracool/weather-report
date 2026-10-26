package com.example.weather_displayer.model;

import java.time.LocalDate;
import java.util.HashMap;

public class cityFiveDayScore {
    String city;
    String name;
    HashMap<LocalDate, ActivityScores> dailyActivityScores;

    public cityFiveDayScore(String city, String name, HashMap<LocalDate, ActivityScores> dailyActivityScores) {
        this.city = city;
        this.name = name;
        this.dailyActivityScores = dailyActivityScores;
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

    public HashMap<LocalDate, ActivityScores> getDailyActivityScores() {
        return dailyActivityScores;
    }

    public void setDailyActivityScores(HashMap<LocalDate, ActivityScores> dailyActivityScores) {
        this.dailyActivityScores = dailyActivityScores;
    }
}

