package com.example.weather_displayer.model.calculateHelper;

import java.util.List;
import java.util.Map;

public class ActivityScoreObject {
    Integer score;
    List<WeatherNameValueObject> subScore;
    List<String> reasons;

    public ActivityScoreObject(Integer score, List<WeatherNameValueObject> subScore, List<String> reasons) {
        this.score = score;
        this.subScore = subScore;
        this.reasons = reasons;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }

    public List<WeatherNameValueObject> getSubScore() {
        return subScore;
    }

    public void setSubScore(List<WeatherNameValueObject> subScore) {
        this.subScore = subScore;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
