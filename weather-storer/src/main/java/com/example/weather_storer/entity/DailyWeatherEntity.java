package com.example.weather_storer.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "daily_weather")
public class DailyWeatherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private String name;
    private LocalDate time;
    private double temperatureMax;
    private double temperatureMin;
    private double temperatureApparentAvg;
    private double windSpeedMax;
    private double windGustMax;
    private double precipitationProbabilityMax;
    private double rainIntensityMax;
    private int uvIndexMax;
    private int weatherCodeMax;
    private String weatherCodeDescription;

    public DailyWeatherEntity() {}

    public DailyWeatherEntity(
            String location,
            String name,
            LocalDate time,
            double temperatureMax,
            double temperatureMin,
            double temperatureApparentAvg,
            double windSpeedMax,
            double windGustMax,
            double precipitationProbabilityMax,
            double rainIntensityMax,
            int uvIndexMax,
            int weatherCodeMax,
            String weatherCodeDescription) {
        this.location = location;
        this.name = name;
        this.time = time;
        this.temperatureMax = temperatureMax;
        this.temperatureMin = temperatureMin;
        this.temperatureApparentAvg = temperatureApparentAvg;
        this.windSpeedMax = windSpeedMax;
        this.windGustMax = windGustMax;
        this.precipitationProbabilityMax = precipitationProbabilityMax;
        this.rainIntensityMax = rainIntensityMax;
        this.uvIndexMax = uvIndexMax;
        this.weatherCodeMax = weatherCodeMax;
        this.weatherCodeDescription = weatherCodeDescription;
    }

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

    public LocalDate getTime() {
        return time;
    }

    public void setTime(LocalDate time) {
        this.time = time;
    }

    public double getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(double temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public double getTemperatureMin() {
        return temperatureMin;
    }

    public void setTemperatureMin(double temperatureMin) {
        this.temperatureMin = temperatureMin;
    }

    public double getTemperatureApparentAvg() {
        return temperatureApparentAvg;
    }

    public void setTemperatureApparentAvg(double temperatureApparentAvg) {
        this.temperatureApparentAvg = temperatureApparentAvg;
    }

    public double getWindSpeedMax() {
        return windSpeedMax;
    }

    public void setWindSpeedMax(double windSpeedMax) {
        this.windSpeedMax = windSpeedMax;
    }

    public double getWindGustMax() {
        return windGustMax;
    }

    public void setWindGustMax(double windGustMax) {
        this.windGustMax = windGustMax;
    }

    public double getPrecipitationProbabilityMax() {
        return precipitationProbabilityMax;
    }

    public void setPrecipitationProbabilityMax(double precipitationProbabilityMax) {
        this.precipitationProbabilityMax = precipitationProbabilityMax;
    }

    public double getRainIntensityMax() {
        return rainIntensityMax;
    }

    public void setRainIntensityMax(double rainIntensityMax) {
        this.rainIntensityMax = rainIntensityMax;
    }

    public int getUvIndexMax() {
        return uvIndexMax;
    }

    public void setUvIndexMax(int uvIndexMax) {
        this.uvIndexMax = uvIndexMax;
    }

    public int getWeatherCodeMax() {
        return weatherCodeMax;
    }

    public void setWeatherCodeMax(int weatherCodeMax) {
        this.weatherCodeMax = weatherCodeMax;
    }

    public String getWeatherCodeDescription() {
        return weatherCodeDescription;
    }

    public void setWeatherCodeDescription(String weatherCodeDescription) {
        this.weatherCodeDescription = weatherCodeDescription;
    }
}
