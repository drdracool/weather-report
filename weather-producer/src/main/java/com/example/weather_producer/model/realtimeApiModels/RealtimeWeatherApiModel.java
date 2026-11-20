package com.example.weather_producer.model.realtimeApiModels;

import com.example.weather_producer.model.Location;

public class RealtimeWeatherApiModel {
    public RealTimeData data;
    Location location;

    public RealtimeWeatherApiModel(RealTimeData data, Location location) {
        this.data = data;
        this.location = location;
    }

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













