package com.example.weather_producer.model;

public class TargetLocationObject {
    String location;
    String zoneId = "";

    public TargetLocationObject(String location) {
        this.location = location;
    }

    public TargetLocationObject(String location, String zoneId) {
        this.location = location;
        this.zoneId = zoneId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }
}
