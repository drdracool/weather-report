package com.example.weather_displayer.model;

import java.util.List;

public class RatingSystem {
    Walking walking;

    public Walking getWalking() {
        return walking;
    }

    public void setWalking(Walking walking) {
        this.walking = walking;
    }
}

class Walking {
    List<RangeAndScore> temperature;
    List<RangeAndScore> precipitation;
    List<RangeAndScore> windSpeed;

    public List<Float> getWeight() {
        return weight;
    }

    public void setWeight(List<Float> weight) {
        this.weight = weight;
    }

    public List<RangeAndScore> getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(List<RangeAndScore> windSpeed) {
        this.windSpeed = windSpeed;
    }

    public List<RangeAndScore> getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(List<RangeAndScore> precipitation) {
        this.precipitation = precipitation;
    }

    public List<RangeAndScore> getTemperature() {
        return temperature;
    }

    public void setTemperature(List<RangeAndScore> temperature) {
        this.temperature = temperature;
    }

    List<Float> weight;


}

class RangeAndScore {
    float min;
    float max;
    int score;

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public float getMax() {
        return max;
    }

    public void setMax(float max) {
        this.max = max;
    }

    public float getMin() {
        return min;
    }

    public void setMin(float min) {
        this.min = min;
    }



}
