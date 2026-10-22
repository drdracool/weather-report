package com.example.weather_displayer.model;

public class CurrentSelection {
    String city;
    Activity activity;
    Integer currentHour;

    public CurrentSelection() {
    }

    public CurrentSelection(String city, Activity activity, Integer currentHour) {
        this.city = city;
        this.activity = activity;
        this.currentHour = currentHour;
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

    public Integer getCurrentHour() {
        return currentHour;
    }

    public void setCurrentHour(Integer currentHour) {
        this.currentHour = currentHour;
    }
}
