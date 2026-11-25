package com.example.weather_producer.model.forcastApiModels;

public class HourlyWeatherValues {
    private double temperature;
    private double temperatureApparent;
    private double precipitationProbability;
    private double windSpeed;
    private double rainIntensity;
    private double windGust;
    private Integer uvIndex;
    private int weatherCode;

    public HourlyWeatherValues(
            double temperature,
            double temperatureApparent,
            double precipitationProbability,
            double windSpeed,
            double rainIntensity,
            double windGust,
            Integer uvIndex,
            int weatherCode) {
        this.temperature = temperature;
        this.temperatureApparent = temperatureApparent;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
        this.rainIntensity = rainIntensity;
        this.windGust = windGust;
        this.uvIndex = uvIndex;
        this.weatherCode = weatherCode;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public Integer getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(Integer uvIndex) {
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
}
