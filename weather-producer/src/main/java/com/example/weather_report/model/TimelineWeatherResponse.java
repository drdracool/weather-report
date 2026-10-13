package com.example.weather_report.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TimelineWeatherResponse {
    public TimelineWeatherResponseData getData() {
        return data;
    }

    public void setData(TimelineWeatherResponseData data) {
        this.data = data;
    }

    TimelineWeatherResponseData data;
}

class TimelineWeatherResponseData {
    public List<TimelineWeatherResponseTimelines> getTimelines() {
        return timelines;
    }

    public void setTimelines(List<TimelineWeatherResponseTimelines> timelines) {
        this.timelines = timelines;
    }

    List<TimelineWeatherResponseTimelines> timelines;
}

class TimelineWeatherResponseTimelines {
    public List<Intervals> getIntervals() {
        return intervals;
    }

    public void setIntervals(List<Intervals> intervals) {
        this.intervals = intervals;
    }

    List<Intervals> intervals;
}

class Intervals {
    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public TimeLineWeatherValues getValues() {
        return values;
    }

    public void setValues(TimeLineWeatherValues values) {
        this.values = values;
    }

    String startTime;
    TimeLineWeatherValues values;
}

class TimeLineWeatherValues {
    public double getTemperatureApparent() {
        return temperatureApparent;
    }

    public void setTemperatureApparent(double temperatureApparent) {
        this.temperatureApparent = temperatureApparent;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getWindGust() {
        return windGust;
    }

    public void setWindGust(double windGust) {
        this.windGust = windGust;
    }

    public double getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(double precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public double getRainIntensity() {
        return rainIntensity;
    }

    public void setRainIntensity(double rainIntensity) {
        this.rainIntensity = rainIntensity;
    }

    public int getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    private double temperatureApparent;
    private double windSpeed;
    private double windGust;
    private double precipitationProbability;
    private double rainIntensity;
    private int uvIndex;
    private int weatherCode;
}
