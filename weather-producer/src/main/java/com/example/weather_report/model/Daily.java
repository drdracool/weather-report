package com.example.weather_report.model;

public class Daily {
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public DailyValues getValues() {
        return values;
    }

    public void setValues(DailyValues values) {
        this.values = values;
    }

    private String time;
    private DailyValues values;
}
