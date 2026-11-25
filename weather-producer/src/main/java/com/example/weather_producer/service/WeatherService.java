package com.example.weather_producer.service;

import com.example.core.model.dtos.*;
import com.example.weather_producer.model.TargetLocationObject;
import com.example.weather_producer.model.forcastApiModels.*;
import com.example.weather_producer.model.realtimeApiModels.RealTimeValue;
import com.example.weather_producer.model.realtimeApiModels.RealtimeWeatherApiModel;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.TextStyle;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class WeatherService {
    @Autowired private WeatherApiClient weatherApiClient;

    @Autowired private GeoApiClient geoApiClient;

    @Autowired private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired private ObjectMapper objectMapper;

    private List<TargetLocationObject> targetLocationList = new ArrayList<>();

    public List<TargetLocationObject> getTargetLocationList() {
        return targetLocationList;
    }

    public void handleNewLocationList(List<String> newLocationList) {
        System.out.println("received new locations: " + newLocationList);
        for (String location : newLocationList) {
            if (targetLocationList.stream()
                    .noneMatch(targetLocationObject ->
                            targetLocationObject.getLocation().equals(location))) {
                TargetLocationObject locationObject = new TargetLocationObject(location);
                targetLocationList.add(locationObject);
            }
        }
    }

    public PreviewWeatherData getWeatherPreview(String location) {
        WeatherAPIModel forecastData = weatherApiClient.getDailyAndHourlyWeather(location);
        String zoneId =
                getTimeZone(
                        forecastData.getLocation().getLat(), forecastData.getLocation().getLon());
        RealtimeWeatherApiModel realTimeData = weatherApiClient.getRealtimeWeather(location);
        return convertWeatherDataToPreview(location, zoneId, forecastData, realTimeData);
    }

    private PreviewWeatherData convertWeatherDataToPreview(
            String location,
            String zoneId,
            WeatherAPIModel forecastData,
            RealtimeWeatherApiModel realtimeData) {
        String name = forecastData.getLocation().getName();
        List<DailyWeatherObject> dailyWeatherObjects = forecastData.getTimelines().getDaily();
        List<HourlyWeatherObject> hourlyWeatherObjects = forecastData.getTimelines().getHourly();
        return new PreviewWeatherData(
                location,
                zoneId,
                name,
                convertRealtimeWeatherToPreview(realtimeData),
                hourlyWeatherObjects.stream()
                        .limit(24)
                        .map(hourlyWeatherObject ->
                                convertHourlyWeatherToPreview(hourlyWeatherObject, zoneId))
                        .toList(),
                dailyWeatherObjects.stream()
                        .map(dailyWeatherObject ->
                                convertDailyWeatherToPreview(dailyWeatherObject, zoneId))
                        .toList());
    }

    private RealtimePreview convertRealtimeWeatherToPreview(RealtimeWeatherApiModel weather) {
        RealTimeValue value = weather.getData().getValues();
        return new RealtimePreview(
                value.getTemperature(),
                value.getTemperatureApparent(),
                value.getPrecipitationProbability(),
                value.getWindSpeed(),
                value.getHumidity(),
                value.getUvIndex(),
                value.getVisibility(),
                value.getPressureSeaLevel(),
                getWeatherCodeDescription(value.getWeatherCode()));
    }

    private HourlyPreview convertHourlyWeatherToPreview(
            HourlyWeatherObject weather, String zoneId) {
        HourlyWeatherValues value = weather.getValues();
        ZonedDateTime zonedDateTime = convertUTCTimeToLocalTime(weather.getTime(), zoneId);
        int hour = zonedDateTime.getHour();
        return new HourlyPreview(
                hour,
                value.getTemperature(),
                value.getPrecipitationProbability(),
                value.getWindSpeed(),
                getWeatherCodeDescription(value.getWeatherCode()));
    }

    private DailyPreview convertDailyWeatherToPreview(DailyWeatherObject weather, String zoneId) {
        DailyWeatherValues value = weather.getValues();
        ZonedDateTime zonedDateTime = convertUTCTimeToLocalTime(weather.getTime(), zoneId);
        String day = zonedDateTime.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String date = String.valueOf(zonedDateTime.getDayOfMonth());
        ZonedDateTime sunrise = convertUTCTimeToLocalTime(value.getSunriseTime(), zoneId);
        ZonedDateTime sunset = convertUTCTimeToLocalTime(value.getSunsetTime(), zoneId);
        return new DailyPreview(
                date + " " + day,
                value.getTemperatureMax(),
                value.getTemperatureMin(),
                value.getPrecipitationProbabilityMax(),
                value.getUvIndexMax() == null ? 0 : value.getUvIndexMax(),
                sunrise.getHour() + ":" + sunrise.getMinute(),
                sunset.getHour() + ":" + sunset.getMinute(),
                getWeatherCodeDescription(value.getWeatherCodeMax()));
    }

    @Scheduled(fixedRate = 100000)
    public void sendWeatherMessage() {
        if (targetLocationList.isEmpty()) return;
        Iterator<TargetLocationObject> iterator = targetLocationList.iterator();
        while (iterator.hasNext()) {
            try {
                WeatherKafkaMessage weatherKafkaMessage = buildWeatherKafkaMessage(iterator.next());
                kafkaTemplate.send(
                        "location-weather",
                        String.valueOf(UUID.randomUUID()),
                        objectMapper.writeValueAsString(weatherKafkaMessage));
            } catch (IllegalArgumentException e) {
                iterator.remove();
            }
        }
    }

    public WeatherKafkaMessage getInitialWeatherData(String location, String zoneId) {
        return buildWeatherKafkaMessage(new TargetLocationObject(location, zoneId));
    }

    public WeatherKafkaMessage buildWeatherKafkaMessage(TargetLocationObject location) {
        WeatherAPIModel data = weatherApiClient.getDailyAndHourlyWeather(location.getLocation());
        String name = data.getLocation().getName();
        List<DailyWeatherDTO> daily = new ArrayList<>();
        List<HourlyWeatherDTO> hourly = new ArrayList<>();

        if (location.getZoneId().isEmpty()) {
            location.setZoneId(
                    getTimeZone(data.getLocation().getLat(), data.getLocation().getLon()));
        }

        for (var dailyData : data.getTimelines().getDaily()) {
            daily.add(
                    convertApiModelToDailyDTO(
                            location, name, dailyData.getTime(), dailyData.getValues()));
        }
        for (var hourlyData : data.getTimelines().getHourly()) {
            hourly.add(
                    convertApiModelToHourlyDTO(
                            location, name, hourlyData.getTime(), hourlyData.getValues()));
        }
        return new WeatherKafkaMessage(location.getLocation(), daily, hourly);
    }

    private String getTimeZone(double lat, double lon) {
        return geoApiClient.getTimeZone(lat, lon).getTimezones().getFirst().getName();
    }

    private ZonedDateTime convertUTCTimeToLocalTime(String time, String zoneId) {
        return ZonedDateTime.ofInstant(Instant.parse(time), ZoneId.of(zoneId));
    }

    private LocalDate convertUTCTimeToLocalDate(String time, String zoneId) {
        return LocalDate.ofInstant(Instant.parse(time), ZoneId.of(zoneId));
    }

    private HourlyWeatherDTO convertApiModelToHourlyDTO(
            TargetLocationObject locationObject,
            String name,
            String time,
            HourlyWeatherValues data) {
        ZonedDateTime zonedDateTime = convertUTCTimeToLocalTime(time, locationObject.getZoneId());
        int hour = zonedDateTime.getHour();

        return new HourlyWeatherDTO(
                locationObject.getLocation(),
                stripName(name),
                convertUTCTimeToLocalDate(time, locationObject.getZoneId()),
                hour,
                data.getTemperature(),
                data.getTemperatureApparent(),
                data.getPrecipitationProbability(),
                data.getWindSpeed(),
                data.getRainIntensity(),
                data.getWindGust(),
                data.getUvIndex() == null ? 0 : data.getUvIndex(),
                data.getWeatherCode(),
                getWeatherCodeDescription(data.getWeatherCode()));
    }

    private DailyWeatherDTO convertApiModelToDailyDTO(
            TargetLocationObject locationObject,
            String name,
            String time,
            DailyWeatherValues data) {
        return new DailyWeatherDTO(
                locationObject.getLocation(),
                stripName(name),
                convertUTCTimeToLocalDate(time, locationObject.getZoneId()),
                data.getTemperatureMax(),
                data.getTemperatureMin(),
                data.getTemperatureApparentAvg(),
                data.getWindSpeedMax(),
                data.getWindGustMax(),
                data.getPrecipitationProbabilityMax(),
                data.getRainIntensityMax(),
                data.getUvIndexMax() == null ? 0 : data.getUvIndexMax(),
                data.getWeatherCodeMax(),
                getWeatherCodeDescription(data.getWeatherCodeMax()));
    }

    private String stripName(String name) {
        String[] parts = name.split(",");
        return parts[0] + ", " + parts[parts.length - 1];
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
        return weatherApiClient.getDailyAndHourlyWeather(location);
    }
}
