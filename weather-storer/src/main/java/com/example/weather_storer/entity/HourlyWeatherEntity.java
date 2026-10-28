package com.example.weather_storer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hourly_weather")
public class HourlyWeatherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String city;

    private String name;

    private String localDate;

    private int hour;

    private double temperatureApparent;
    private double precipitationProbability;
    private double windSpeed;
    private double rainIntensity;
    private double windGust;
    private int uvIndex;
    private int weatherCode;

    public HourlyWeatherEntity() {
    }

    public HourlyWeatherEntity(String city, String name, String localDate, int hour, double temperatureApparent, double precipitationProbability, double windSpeed, double rainIntensity, double windGust, int uvIndex, int weatherCode) {
        this.city = city;
        this.name = name;
        this.localDate = localDate;
        this.hour = hour;
        this.temperatureApparent = temperatureApparent;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
        this.rainIntensity = rainIntensity;
        this.windGust = windGust;
        this.uvIndex = uvIndex;
        this.weatherCode = weatherCode;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public int getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }

    public double getWindGust() {
        return windGust;
    }

    public void setWindGust(double windGust) {
        this.windGust = windGust;
    }

    public double getRainIntensity() {
        return rainIntensity;
    }

    public void setRainIntensity(double rainIntensity) {
        this.rainIntensity = rainIntensity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(double precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public double getTemperatureApparent() {
        return temperatureApparent;
    }

    public void setTemperatureApparent(double temperatureApparent) {
        this.temperatureApparent = temperatureApparent;
    }

    public String getLocalDate() {
        return localDate;
    }

    public void setLocalDate(String localDate) {
        this.localDate = localDate;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
