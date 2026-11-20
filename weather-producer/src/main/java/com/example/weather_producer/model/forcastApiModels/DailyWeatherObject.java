package com.example.weather_producer.model.forcastApiModels;

public class DailyWeatherObject {
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public DailyWeatherValues getValues() {
        return values;
    }

    public void setValues(DailyWeatherValues values) {
        this.values = values;
    }

    private String time;
    private DailyWeatherValues values;

    public DailyWeatherObject(String time, DailyWeatherValues values) {
        this.time = time;
        this.values = values;
    }
}
