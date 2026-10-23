package com.example.core.model;

import java.util.List;

public class CityWeatherForcast {
    List<WeatherObject> daily;
    List<WeatherObject> hourly;

    public List<WeatherObject> getDaily() {
        return daily;
    }

    public void setDaily(List<WeatherObject> daily) {
        this.daily = daily;
    }

    public List<WeatherObject> getHourly() {
        return hourly;
    }

    public void setHourly(List<WeatherObject> hourly) {
        this.hourly = hourly;
    }
}
