package com.example.weather_report.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DailyWeatherResponse {
    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public TimeLines getTimelines() {
        return timelines;
    }

    public void setTimelines(TimeLines timelines) {
        this.timelines = timelines;
    }

    private TimeLines timelines;
    private Location location;
}

class TimeLines {
    public List<Daily> getDaily() {
        return daily;
    }

    public void setDaily(List<Daily> daily) {
        this.daily = daily;
    }

    List<Daily> daily;
}

class Daily {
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

class DailyValues {
    private int humidityAvg;
    private String sunriseTime;
    private String sunsetTime;
    private float temperatureMax;
    private float temperatureMin;
    private int uvIndexMin;
    private int uvIndexMax;
    private int windDirectionAvg;
    private float windSpeedAvg;

    public int getHumidityAvg() {
        return humidityAvg;
    }

    public void setHumidityAvg(int humidityAvg) {
        this.humidityAvg = humidityAvg;
    }

    public String getSunriseTime() {
        return sunriseTime;
    }

    public void setSunriseTime(String sunriseTime) {
        this.sunriseTime = sunriseTime;
    }

    public String getSunsetTime() {
        return sunsetTime;
    }

    public void setSunsetTime(String sunsetTime) {
        this.sunsetTime = sunsetTime;
    }

    public float getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(float temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public float getTemperatureMin() {
        return temperatureMin;
    }

    public void setTemperatureMin(float temperatureMin) {
        this.temperatureMin = temperatureMin;
    }

    public int getUvIndexMin() {
        return uvIndexMin;
    }

    public void setUvIndexMin(int uvIndexMin) {
        this.uvIndexMin = uvIndexMin;
    }

    public int getUvIndexMax() {
        return uvIndexMax;
    }

    public void setUvIndexMax(int uvIndexMax) {
        this.uvIndexMax = uvIndexMax;
    }

    public int getWindDirectionAvg() {
        return windDirectionAvg;
    }

    public void setWindDirectionAvg(int windDirectionAvg) {
        this.windDirectionAvg = windDirectionAvg;
    }

    public float getWindSpeedAvg() {
        return windSpeedAvg;
    }

    public void setWindSpeedAvg(float windSpeedAvg) {
        this.windSpeedAvg = windSpeedAvg;
    }
}
