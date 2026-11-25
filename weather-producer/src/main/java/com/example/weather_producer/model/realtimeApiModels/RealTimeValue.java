package com.example.weather_producer.model.realtimeApiModels;

public class RealTimeValue {
    private double temperature;
    private double temperatureApparent;
    private double precipitationProbability;
    private double windSpeed;
    private int humidity;
    private int uvIndex;
    private double visibility;
    private double pressureSeaLevel;
    private int weatherCode;

    public RealTimeValue(
            double temperature,
            double temperatureApparent,
            double precipitationProbability,
            double windSpeed,
            int humidity,
            int uvIndex,
            double visibility,
            double pressureSeaLevel,
            int weatherCode) {
        this.temperature = temperature;
        this.temperatureApparent = temperatureApparent;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
        this.humidity = humidity;
        this.uvIndex = uvIndex;
        this.visibility = visibility;
        this.pressureSeaLevel = pressureSeaLevel;
        this.weatherCode = weatherCode;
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

    public int getHumidity() {
        return humidity;
    }

    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }

    public int getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(int uvIndex) {
        this.uvIndex = uvIndex;
    }

    public double getVisibility() {
        return visibility;
    }

    public void setVisibility(double visibility) {
        this.visibility = visibility;
    }

    public double getPressureSeaLevel() {
        return pressureSeaLevel;
    }

    public void setPressureSeaLevel(double pressureSeaLevel) {
        this.pressureSeaLevel = pressureSeaLevel;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }
}
