package com.example.weather_displayer.model.calculateHelper;

import java.util.List;

public class ActivityScoreObject {
    Integer score;
    List<String> reasons;

    public ActivityScoreObject(Integer score, List<String> reasons) {
        this.score = score;
        this.reasons = reasons;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
