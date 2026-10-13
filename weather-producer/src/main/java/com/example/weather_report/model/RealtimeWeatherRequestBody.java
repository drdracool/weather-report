package com.example.weather_report.model;

import java.util.List;

public class RealtimeWeatherRequestBody {
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    String location;
    List<String> fields;
    String endTime;

    public RealtimeWeatherRequestBody(String location, List<String> fields, String endTime) {
        this.location = location;
        this.fields = fields;
        this.endTime = endTime;
    }
}
