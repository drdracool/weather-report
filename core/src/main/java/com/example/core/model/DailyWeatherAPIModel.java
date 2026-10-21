package com.example.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DailyWeatherAPIModel {

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public DailyList getTimelines() {
        return timelines;
    }

    public void setTimelines(DailyList timelines) {
        this.timelines = timelines;
    }

    private DailyList timelines;
    private Location location;
}

