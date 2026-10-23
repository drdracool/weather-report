package com.example.weather_displayer.model;

public class ActivityScores {
    Integer walkingScore;
    Integer cyclingScore;
    Integer motorcyclingScore;
    Integer picnickingScore;

    public ActivityScores(Integer walkingScore, Integer cyclingScore, Integer motorcyclingScore, Integer picnickingScore) {
        this.walkingScore = walkingScore;
        this.cyclingScore = cyclingScore;
        this.motorcyclingScore = motorcyclingScore;
        this.picnickingScore = picnickingScore;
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
