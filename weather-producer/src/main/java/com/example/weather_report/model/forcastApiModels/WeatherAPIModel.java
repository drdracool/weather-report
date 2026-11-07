package com.example.weather_report.model.forcastApiModels;

import com.example.weather_report.model.Location;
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

