package com.example.core.model.apiModels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherAPIModel {

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public LocationWeatherForcast getTimelines() {
        return timelines;
    }

    public void setTimelines(LocationWeatherForcast timelines) {
        this.timelines = timelines;
    }

    private LocationWeatherForcast timelines;
    private Location location;
}

