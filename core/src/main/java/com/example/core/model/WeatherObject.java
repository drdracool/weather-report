package com.example.core.model;

public class WeatherObject {
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public WeatherValues getValues() {
        return values;
    }

    public void setValues(WeatherValues values) {
        this.values = values;
    }

    private String time;
    private WeatherValues values;
}
