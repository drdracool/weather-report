package com.example.weather_producer.model.geoApiModels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoApiResponse {
    List<TimeZone> timezones;

    public GeoApiResponse(List<TimeZone> timezones) {
        this.timezones = timezones;
    }

    public List<TimeZone> getTimezones() {
        return timezones;
    }

    public void setTimezones(List<TimeZone> timezones) {
        this.timezones = timezones;
    }
}

