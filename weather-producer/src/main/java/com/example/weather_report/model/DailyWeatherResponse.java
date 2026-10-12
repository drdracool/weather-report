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
    public double getTemperatureApparentAvg() {
        return temperatureApparentAvg;
    }

    public void setTemperatureApparentAvg(double temperatureApparentAvg) {
        this.temperatureApparentAvg = temperatureApparentAvg;
    }

    public double getWindSpeedAvg() {
        return windSpeedAvg;
    }

    public void setWindSpeedAvg(double windSpeedAvg) {
        this.windSpeedAvg = windSpeedAvg;
    }

    public double getWindGustAvg() {
        return windGustAvg;
    }

    public void setWindGustAvg(double windGustAvg) {
        this.windGustAvg = windGustAvg;
    }

    public double getPrecipitationProbabilityAvg() {
        return precipitationProbabilityAvg;
    }

    public void setPrecipitationProbabilityAvg(double precipitationProbabilityAvg) {
        this.precipitationProbabilityAvg = precipitationProbabilityAvg;
    }

    public double getRainIntensityAvg() {
        return rainIntensityAvg;
    }

    public void setRainIntensityAvg(double rainIntensityAvg) {
        this.rainIntensityAvg = rainIntensityAvg;
    }

    public int getUvIndexAvg() {
        return uvIndexAvg;
    }

    public void setUvIndexAvg(int uvIndexAvg) {
        this.uvIndexAvg = uvIndexAvg;
    }

    public int getWeatherCodeMax() {
        return weatherCodeMax;
    }

    public void setWeatherCodeMax(int weatherCodeMax) {
        this.weatherCodeMax = weatherCodeMax;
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

    private double temperatureApparentAvg;
    private double windSpeedAvg;
    private double windGustAvg;
    private double precipitationProbabilityAvg;
    private double rainIntensityAvg;
    private int uvIndexAvg;
    private int weatherCodeMax;
    private String sunriseTime;
    private String sunsetTime;


}
