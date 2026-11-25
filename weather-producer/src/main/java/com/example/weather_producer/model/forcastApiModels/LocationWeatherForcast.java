package com.example.weather_producer.model.forcastApiModels;

import java.util.List;

public class LocationWeatherForcast {
    List<DailyWeatherObject> daily;
    List<HourlyWeatherObject> hourly;

    public LocationWeatherForcast(
            List<DailyWeatherObject> daily, List<HourlyWeatherObject> hourly) {
        this.daily = daily;
        this.hourly = hourly;
    }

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
