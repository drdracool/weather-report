package com.example.weather_producer.model.forcastApiModels;

public class DailyWeatherValues {
    private String sunriseTime;
    private String sunsetTime;
    private double temperatureMax;
    private double temperatureMin;
    private double temperatureApparentAvg;
    private double windSpeedMax;
    private double windGustMax;
    private double precipitationProbabilityMax;
    private double rainIntensityMax;
    private Integer uvIndexMax;
    private int weatherCodeMax;

    public DailyWeatherValues(
            String sunriseTime,
            String sunsetTime,
            double temperatureMax,
            double temperatureMin,
            double temperatureApparentAvg,
            double windSpeedMax,
            double windGustMax,
            double precipitationProbabilityMax,
            double rainIntensityMax,
            Integer uvIndexMax,
            int weatherCodeMax) {
        this.sunriseTime = sunriseTime;
        this.sunsetTime = sunsetTime;
        this.temperatureMax = temperatureMax;
        this.temperatureMin = temperatureMin;
        this.temperatureApparentAvg = temperatureApparentAvg;
        this.windSpeedMax = windSpeedMax;
        this.windGustMax = windGustMax;
        this.precipitationProbabilityMax = precipitationProbabilityMax;
        this.rainIntensityMax = rainIntensityMax;
        this.uvIndexMax = uvIndexMax;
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

    public int getWeatherCodeMax() {
        return weatherCodeMax;
    }

    public void setWeatherCodeMax(int weatherCodeMax) {
        this.weatherCodeMax = weatherCodeMax;
    }

    public Integer getUvIndexMax() {
        return uvIndexMax;
    }

    public void setUvIndexMax(Integer uvIndexMax) {
        this.uvIndexMax = uvIndexMax;
    }

    public double getRainIntensityMax() {
        return rainIntensityMax;
    }

    public void setRainIntensityMax(double rainIntensityMax) {
        this.rainIntensityMax = rainIntensityMax;
    }

    public double getPrecipitationProbabilityMax() {
        return precipitationProbabilityMax;
    }

    public void setPrecipitationProbabilityMax(double precipitationProbabilityMax) {
        this.precipitationProbabilityMax = precipitationProbabilityMax;
    }

    public double getWindGustMax() {
        return windGustMax;
    }

    public void setWindGustMax(double windGustMax) {
        this.windGustMax = windGustMax;
    }

    public double getWindSpeedMax() {
        return windSpeedMax;
    }

    public void setWindSpeedMax(double windSpeedMax) {
        this.windSpeedMax = windSpeedMax;
    }

    public double getTemperatureApparentAvg() {
        return temperatureApparentAvg;
    }

    public void setTemperatureApparentAvg(double temperatureApparentAvg) {
        this.temperatureApparentAvg = temperatureApparentAvg;
    }
}
