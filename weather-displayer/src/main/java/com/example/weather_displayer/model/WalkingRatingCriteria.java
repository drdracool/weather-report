package com.example.weather_displayer.model;

import java.util.List;

public class WalkingRatingCriteria extends BasicActivityRatingCriteria {
    List<ScoreObject> temperatureApparent;
    List<ScoreObject> precipitationProbability;
    List<ScoreObject> windSpeed;

    public List<ScoreObject> getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(List<ScoreObject> windSpeed) {
        this.windSpeed = windSpeed;
    }

    public List<ScoreObject> getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(List<ScoreObject> precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public List<ScoreObject> getTemperatureApparent() {
        return temperatureApparent;
    }

    public void setTemperatureApparent(List<ScoreObject> temperatureApparent) {
        this.temperatureApparent = temperatureApparent;
    }
}
