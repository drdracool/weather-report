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

    public CityWeatherForcast getTimelines() {
        return timelines;
    }

    public void setTimelines(CityWeatherForcast timelines) {
        this.timelines = timelines;
    }

    private CityWeatherForcast timelines;
    private Location location;
}

