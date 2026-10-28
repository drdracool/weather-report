package com.example.weather_displayer.model.calculateHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityRatingCriteria {
    List<ScoreObject> temperature;
    List<ScoreObject> precipitation;
    List<ScoreObject> wind;
    List<ScoreObject> uvIndex = new ArrayList<>();
    Map<String, Float> weightMap = new HashMap<>();

    public Map<String, Float> getWeightMap() {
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


    public void setWeightMap(Map<String, Float> weightMap) {
        this.weightMap = weightMap;
    }
}
