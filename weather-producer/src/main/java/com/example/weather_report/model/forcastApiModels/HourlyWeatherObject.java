package com.example.weather_report.model.forcastApiModels;

public class HourlyWeatherObject {
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public HourlyWeatherValues getValues() {
        return values;
    }

    public void setValues(HourlyWeatherValues values) {
        this.values = values;
    }

    private String time;
    private HourlyWeatherValues values;
}
