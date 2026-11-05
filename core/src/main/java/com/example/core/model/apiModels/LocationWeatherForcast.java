package com.example.core.model.apiModels;

import java.util.List;

public class LocationWeatherForcast {
    List<DailyWeatherObject> daily;
    List<HourlyWeatherObject> hourly;

    public List<DailyWeatherObject> getDaily() {
        return daily;
    }

    public void setDaily(List<DailyWeatherObject> daily) {
        this.daily = daily;
    }

    public List<HourlyWeatherObject> getHourly() {
        return hourly;
    }

    public void setHourly(List<HourlyWeatherObject> hourly) {
        this.hourly = hourly;
    }
}
