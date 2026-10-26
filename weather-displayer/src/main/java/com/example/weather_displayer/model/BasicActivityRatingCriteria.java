package com.example.weather_displayer.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BasicActivityRatingCriteria {
    List<ScoreObject> temperature;
    List<ScoreObject> precipitation;
    List<ScoreObject> wind;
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

    public void setWind(List<ScoreObject> wind) {
        this.wind = wind;
    }


    public void setWeightMap(Map<String, Float> weightMap) {
        this.weightMap = weightMap;
    }
}
