package com.example.weather_report.service;

import com.example.core.model.dtos.*;
import com.example.weather_report.model.forcastApiModels.*;
import com.example.weather_report.model.realtimeApiModels.RealTimeValue;
import com.example.weather_report.model.realtimeApiModels.RealtimeWeatherApiModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class WeatherService {
    @Autowired
    private WeatherApiService weatherApiService;

    @Autowired
    private KafkaTemplate<String, WeatherKafkaMessage> kafkaTemplate;

    private List<String> targetLocationList = new ArrayList<>();

    public void handleNewLocationList(List<String> newLocationList) {
        targetLocationList = newLocationList;
        sendWeatherMessage(targetLocationList);
        System.out.println("new target location list: " + targetLocationList);
    }

    public PreviewWeatherData getPreviewWeatherData(String location) {
        WeatherAPIModel forecastData = weatherApiService.getDailyAndHourlyWeather(location);
        RealtimeWeatherApiModel realTimeData = weatherApiService.getRealtimeWeather(location);
        return convertWeatherDataToPreview(location, forecastData, realTimeData);
    }

    private PreviewWeatherData convertWeatherDataToPreview(String location, WeatherAPIModel forecastData, RealtimeWeatherApiModel realtimeData) {
        String name = forecastData.getLocation().getName();
        List<DailyWeatherObject> dailyWeatherObjects = forecastData.getTimelines().getDaily();
        List<HourlyWeatherObject> hourlyWeatherObjects = forecastData.getTimelines().getHourly();
        return new PreviewWeatherData(location,
                name,
                convertRealtimeWeatherToPreview(realtimeData),
                hourlyWeatherObjects.stream().limit(24).map(this::convertHourlyWeatherToPreview).toList(),
                dailyWeatherObjects.stream().map(this::convertDailyWeatherToPreview).toList());
    }

    private RealtimePreview convertRealtimeWeatherToPreview(RealtimeWeatherApiModel weather) {
        RealTimeValue value = weather.getData().getValues();
        return new RealtimePreview(value.getTemperature(),
                                value.getTemperatureApparent(),
                                value.getPrecipitationProbability(),
                                value.getWindSpeed(),
                                value.getHumidity(),
                                value.getUvIndex(),
                                value.getVisibility(),
                                value.getPressureSeaLevel(),
                                getWeatherCodeDescription(value.getWeatherCode()));
    }

    private HourlyPreview convertHourlyWeatherToPreview(HourlyWeatherObject weather) {
        HourlyWeatherValues value = weather.getValues();
        return new HourlyPreview(weather.getTime(),
                value.getTemperature(),
                value.getPrecipitationProbability(),
                value.getWindSpeed(),
                getWeatherCodeDescription(value.getWeatherCode()));
    }

    private DailyPreview convertDailyWeatherToPreview(DailyWeatherObject weather) {
        DailyWeatherValues value = weather.getValues();
        return new DailyPreview(weather.getTime(),
                value.getTemperatureMax(),
                value.getTemperatureMin(),
                value.getPrecipitationProbabilityMax(),
                value.getUvIndexMax(),
                value.getSunriseTime(),
                value.getSunsetTime(),
                getWeatherCodeDescription(value.getWeatherCodeMax()));
    }

    public void sendWeatherMessage(List<String> locations) {
        for (var location : locations) {
            kafkaTemplate.send("location-weather", String.valueOf(UUID.randomUUID()), buildWeatherKafkaMessage(location));
        }
    }

    public WeatherKafkaMessage buildWeatherKafkaMessage(String location) {
        WeatherAPIModel data = weatherApiService.getDailyAndHourlyWeather(location);
        String name = data.getLocation().getName();
        List<DailyWeatherDTO> daily = new ArrayList<>();
        List<HourlyWeatherDTO> hourly = new ArrayList<>();
        for (var dailyData : data.getTimelines().getDaily()) {
            LocalDate localDate = LocalDate.parse(dailyData.getTime().substring(0, 10));
            daily.add(convertApiModelToDailyDTO(location, name, localDate, dailyData.getValues()));
        }
        for (var hourlyData : data.getTimelines().getHourly()) {
            LocalDate localDate = LocalDate.parse(hourlyData.getTime().substring(0, 10));
            int hour = Integer.parseInt(hourlyData.getTime().substring(11, 13));
            hourly.add(convertApiModelToHourlyDTO(location, name, localDate, hour, hourlyData.getValues()));
        }
        return new WeatherKafkaMessage(location, daily, hourly);
    }

    private HourlyWeatherDTO convertApiModelToHourlyDTO(String location, String name, LocalDate day, int hour, HourlyWeatherValues data) {
        return new HourlyWeatherDTO(location,
                name,
                day,
                hour,
                data.getTemperature(),
                data.getTemperatureApparent(),
                data.getPrecipitationProbability(),
                data.getWindSpeed(),
                data.getRainIntensity(),
                data.getWindGust(),
                data.getUvIndex(),
                data.getWeatherCode(),
                getWeatherCodeDescription(data.getWeatherCode()));
    }

    private DailyWeatherDTO convertApiModelToDailyDTO(String location, String name, LocalDate day, DailyWeatherValues data) {
        return new DailyWeatherDTO(location,
                name,
                day,
                data.getSunriseTime(),
                data.getSunsetTime(),
                data.getTemperatureMax(),
                data.getTemperatureMin(),
                data.getTemperatureApparentAvg(),
                data.getWindSpeedMax(),
                data.getWindGustMax(),
                data.getPrecipitationProbabilityMax(),
                data.getRainIntensityMax(),
                data.getUvIndexMax(),
                data.getWeatherCodeMax(),
                getWeatherCodeDescription(data.getWeatherCodeMax()));
    }

    private String getWeatherCodeDescription(Integer code) {
        return switch (code) {
            case 0 -> "Unknown";
            case 1000 -> "Clear, Sunny";
            case 1100 -> "Mostly Clear";
            case 1101 -> "Partly Cloudy";
            case 1102 -> "Mostly Cloudy";
            case 1001 -> "Cloudy";
            case 2000 -> "Fog";
            case 2100 -> "Light Fog";
            case 4000 -> "Drizzle";
            case 4001 -> "Rain";
            case 4200 -> "Light Rain";
            case 4201 -> "Heavy Rain";
            case 5000 -> "Snow";
            case 5001 -> "Flurries";
            case 5100 -> "Light Snow";
            case 5101 -> "Heavy Snow";
            case 6000 -> "Freezing Drizzle";
            case 6001 -> "Freezing Rain";
            case 6200 -> "Light Freezing Rain";
            case 6201 -> "Heavy Freezing Rain";
            case 7000 -> "Ice Pellets";
            case 7101 -> "Heavy Ice Pellets";
            case 7102 -> "Light Ice Pellets";
            case 8000 -> "Thunderstorm";
            default -> "Unknown";
        };
    }

    public WeatherAPIModel getDailyAndHourlyWeather(String location) {
        return weatherApiService.getDailyAndHourlyWeather(location);
    }
}
