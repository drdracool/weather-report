package com.example.core.model.apiModels;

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
}
