package com.example.weather_displayer.model;

import java.util.HashMap;

public class ActivityScores {
    Integer walkingScore;
    HashMap<String, String> walkingScoreReason = new HashMap<>();
    Integer cyclingScore;
    HashMap<String, String> cyclingScoreReason = new HashMap<>();
    Integer motorcyclingScore;
    HashMap<String, String> motorcyclingScoreReason = new HashMap<>();
    Integer picnickingScore;
    HashMap<String, String> picnickingScoreReason = new HashMap<>();

    public ActivityScores(Integer walkingScore, Integer cyclingScore, Integer motorcyclingScore, Integer picnickingScore) {
        this.walkingScore = walkingScore;
        this.cyclingScore = cyclingScore;
        this.motorcyclingScore = motorcyclingScore;
        this.picnickingScore = picnickingScore;
    }

    public HashMap<String, String> getWalkingScoreReason() {
        return walkingScoreReason;
    }

    public void setWalkingScoreReason(HashMap<String, String> walkingScoreReason) {
        this.walkingScoreReason = walkingScoreReason;
    }

    public HashMap<String, String> getCyclingScoreReason() {
        return cyclingScoreReason;
    }

    public void setCyclingScoreReason(HashMap<String, String> cyclingScoreReason) {
        this.cyclingScoreReason = cyclingScoreReason;
    }

    public HashMap<String, String> getMotorcyclingScoreReason() {
        return motorcyclingScoreReason;
    }

    public void setMotorcyclingScoreReason(HashMap<String, String> motorcyclingScoreReason) {
        this.motorcyclingScoreReason = motorcyclingScoreReason;
    }

    public HashMap<String, String> getPicnickingScoreReason() {
        return picnickingScoreReason;
    }

    public void setPicnickingScoreReason(HashMap<String, String> picnickingScoreReason) {
        this.picnickingScoreReason = picnickingScoreReason;
    }

    public Integer getWalkingScore() {
        return walkingScore;
    }

    public void setWalkingScore(Integer walkingScore) {
        this.walkingScore = walkingScore;
    }

    public Integer getCyclingScore() {
        return cyclingScore;
    }

    public void setCyclingScore(Integer cyclingScore) {
        this.cyclingScore = cyclingScore;
    }

    public Integer getMotorcyclingScore() {
        return motorcyclingScore;
    }

    public void setMotorcyclingScore(Integer motorcyclingScore) {
        this.motorcyclingScore = motorcyclingScore;
    }

    public Integer getPicnickingScore() {
        return picnickingScore;
    }

    public void setPicnickingScore(Integer picnickingScore) {
        this.picnickingScore = picnickingScore;
    }
}
