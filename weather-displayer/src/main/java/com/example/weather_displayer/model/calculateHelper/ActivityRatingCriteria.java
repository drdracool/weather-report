package com.example.weather_displayer.model.calculateHelper;

import java.util.*;

public class ActivityRatingCriteria {
    List<ScoreObject> temperature;
    List<ScoreObject> precipitation;
    List<ScoreObject> wind;
    List<ScoreObject> uvIndex;
    Map<WeatherField, Float> weightMap = new LinkedHashMap<>();
    Map<WeatherField, List<Range>> zones = new LinkedHashMap<>();

    public Map<WeatherField, Float> getWeightMap() {
        return weightMap;
    }

    public List<ScoreObject> getTemperature() {
        return temperature;
    }

    public void setTemperature(List<ScoreObject> temperature) {
        this.temperature = temperature;
    }

    public List<ScoreObject> getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(List<ScoreObject> precipitation) {
        this.precipitation = precipitation;
    }

    public List<ScoreObject> getWind() {
        return wind;
    }

    public List<ScoreObject> getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(List<ScoreObject> uvIndex) {
        this.uvIndex = uvIndex;
    }

    public void setWind(List<ScoreObject> wind) {
        this.wind = wind;
    }

    public void setWeightMap(Map<WeatherField, Float> weightMap) {
        this.weightMap = weightMap;
    }

    public Map<WeatherField, List<Range>> getZones() {
        return zones;
    }

    public void setZones(Map<WeatherField, List<Range>> zones) {
        this.zones = zones;
    }
}
