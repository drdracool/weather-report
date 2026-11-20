package com.example.weather_producer.model.forcastApiModels;

public class HourlyWeatherObject {
    private String time;
    private HourlyWeatherValues values;


    public HourlyWeatherObject(String time, HourlyWeatherValues values) {
        this.time = time;
        this.values = values;
    }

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

}
