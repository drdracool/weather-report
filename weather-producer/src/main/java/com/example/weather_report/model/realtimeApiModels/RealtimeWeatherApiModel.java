package com.example.weather_report.model.realtimeApiModels;

import com.example.weather_report.model.Location;

public class RealtimeWeatherApiModel {
    public RealTimeData data;
    Location location;

    public RealTimeData getData() {
        return data;
    }

    public void setData(RealTimeData data) {
        this.data = data;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}













