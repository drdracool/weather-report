package com.example.weather_storer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "weather")
public class WeatherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public WeatherEntity() {
    }

    public WeatherEntity(boolean isDailyWeather, String city, String name, String time, double temperatureApparentAvg, double windSpeedAvg, double windGustAvg, double precipitationProbabilityAvg, double rainIntensityAvg, int uvIndexAvg, int weatherCodeMax, String sunriseTime, String sunsetTime) {
        this.isDailyWeather = isDailyWeather;
        this.city = city;
        this.name = name;
        this.time = time;
        this.temperatureApparentAvg = temperatureApparentAvg;
        this.windSpeedAvg = windSpeedAvg;
        this.windGustAvg = windGustAvg;
        this.precipitationProbabilityAvg = precipitationProbabilityAvg;
        this.rainIntensityAvg = rainIntensityAvg;
        this.uvIndexAvg = uvIndexAvg;
        this.weatherCodeMax = weatherCodeMax;
        this.sunriseTime = sunriseTime;
        this.sunsetTime = sunsetTime;
    }

    boolean isDailyWeather;

    private String city;

    private String name;

    private String time;

    private double temperatureApparentAvg;
    private double windSpeedAvg;
    private double windGustAvg;
    private double precipitationProbabilityAvg;
    private double rainIntensityAvg;
    private int uvIndexAvg;
    private int weatherCodeMax;
    private String sunriseTime;
    private String sunsetTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isDailyWeather() {
        return isDailyWeather;
    }

    public void setDailyWeather(boolean dailyWeather) {
        isDailyWeather = dailyWeather;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public double getTemperatureApparentAvg() {
        return temperatureApparentAvg;
    }

    public void setTemperatureApparentAvg(double temperatureApparentAvg) {
        this.temperatureApparentAvg = temperatureApparentAvg;
    }

    public double getWindSpeedAvg() {
        return windSpeedAvg;
    }

    public void setWindSpeedAvg(double windSpeedAvg) {
        this.windSpeedAvg = windSpeedAvg;
    }

    public double getWindGustAvg() {
        return windGustAvg;
    }

    public void setWindGustAvg(double windGustAvg) {
        this.windGustAvg = windGustAvg;
    }

    public double getPrecipitationProbabilityAvg() {
        return precipitationProbabilityAvg;
    }

    public void setPrecipitationProbabilityAvg(double precipitationProbabilityAvg) {
        this.precipitationProbabilityAvg = precipitationProbabilityAvg;
    }

    public double getRainIntensityAvg() {
        return rainIntensityAvg;
    }

    public void setRainIntensityAvg(double rainIntensityAvg) {
        this.rainIntensityAvg = rainIntensityAvg;
    }

    public int getUvIndexAvg() {
        return uvIndexAvg;
    }

    public void setUvIndexAvg(int uvIndexAvg) {
        this.uvIndexAvg = uvIndexAvg;
    }

    public int getWeatherCodeMax() {
        return weatherCodeMax;
    }

    public void setWeatherCodeMax(int weatherCodeMax) {
        this.weatherCodeMax = weatherCodeMax;
    }

    public String getSunriseTime() {
        return sunriseTime;
    }

    public void setSunriseTime(String sunriseTime) {
        this.sunriseTime = sunriseTime;
    }

    public String getSunsetTime() {
        return sunsetTime;
    }

    public void setSunsetTime(String sunsetTime) {
        this.sunsetTime = sunsetTime;
    }
}
