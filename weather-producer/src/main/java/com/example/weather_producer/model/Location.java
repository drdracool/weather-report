package com.example.weather_producer.model;


public class Location {
    public float getLat() {
        return lat;
    }

    public void setLat(float lat) {
        this.lat = lat;
    }

    public float getLon() {
        return lon;
    }

    public void setLon(float lon) {
        this.lon = lon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private float lat;
    private float lon;
    private String name;

    public Location(float lat, float lon, String name) {
        this.lat = lat;
        this.name = name;
        this.lon = lon;
    }
}
