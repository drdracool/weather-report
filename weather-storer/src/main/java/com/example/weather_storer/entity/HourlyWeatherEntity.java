package com.example.weather_storer.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "hourly_weather")
public class HourlyWeatherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private String name;
    private LocalDate date;
    private int hour;
    private double temperature;
    private double temperatureApparent;
    private double precipitationProbability;
    private double windSpeed;
    private double rainIntensity;
    private double windGust;
    private int uvIndex;
    private int weatherCode;
    private String weatherCodeDescription;

    public HourlyWeatherEntity(
            String location,
            String name,
            LocalDate date,
            int hour,
            double temperature,
            double temperatureApparent,
            double precipitationProbability,
            double windSpeed,
            double rainIntensity,
            double windGust,
            int uvIndex,
            int weatherCode,
            String weatherCodeDescription) {
        this.location = location;
        this.name = name;
        this.date = date;
        this.hour = hour;
        this.temperature = temperature;
        this.temperatureApparent = temperatureApparent;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
        this.rainIntensity = rainIntensity;
        this.windGust = windGust;
        this.uvIndex = uvIndex;
        this.weatherCode = weatherCode;
        this.weatherCodeDescription = weatherCodeDescription;
    }

    public HourlyWeatherEntity() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getTemperatureApparent() {
        return temperatureApparent;
    }

    public void setTemperatureApparent(double temperatureApparent) {
        this.temperatureApparent = temperatureApparent;
    }

    public double getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(double precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getRainIntensity() {
        return rainIntensity;
    }

    public void setRainIntensity(double rainIntensity) {
        this.rainIntensity = rainIntensity;
    }

    public double getWindGust() {
        return windGust;
    }

    public void setWindGust(double windGust) {
        this.windGust = windGust;
    }

    public int getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getWeatherCodeDescription() {
        return weatherCodeDescription;
    }

    public void setWeatherCodeDescription(String weatherCodeDescription) {
        this.weatherCodeDescription = weatherCodeDescription;
    }
}
