package com.example.weather_storer.service;

import com.example.core.model.*;
import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.PreviewWeatherData;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_storer.entity.DailyWeatherEntity;
import com.example.weather_storer.entity.HourlyWeatherEntity;
import com.example.weather_storer.repository.DailyWeatherRepository;
import com.example.weather_storer.repository.HourlyWeatherRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private DailyWeatherRepository dailyWeatherRepository;

    @Autowired
    private HourlyWeatherRepository hourlyWeatherRepository;

    @Autowired
    private SubscriptionKafkaProducer subscriptionKafkaProducer;

    private final List<String> targetLocationList = List.of("tokyo");
//    private final List<String> targetLocationList = List.of("vienna", "shanghai", "tokyo");

    @PostConstruct
    private void initialize() {
        LocationList list = new LocationList(targetLocationList);
        System.out.println("sending target location list: " + targetLocationList);
        subscriptionKafkaProducer.sendMessage(list);
    }

    public void upsertWeather(WeatherKafkaMessage message) {
        dailyWeatherRepository.deleteByLocation(message.location());
        for (var dailyWeather : message.daily()) {
            saveDailyWeatherData(dailyWeather);
        }

        hourlyWeatherRepository.deleteByLocation(message.location());
        for (var hourlyWeather : message.hourly()) {
            saveHourlyWeatherData(hourlyWeather);
        }
    }

    public PreviewWeatherData getWeatherPreview(String location) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("location", location);
        try {
            ResponseEntity<PreviewWeatherData> response = restTemplate.exchange("http://localhost:8080/getWeatherPreview", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {});
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            System.out.println(e);
            throw new ResponseStatusException(NOT_FOUND, "Location not found");
        }
    }

    private void saveDailyWeatherData(DailyWeatherDTO weather) {
        DailyWeatherEntity entity = new DailyWeatherEntity(
                weather.location(),
                weather.name(),
                weather.time(),
                weather.temperatureMax(),
                weather.temperatureMin(),
                weather.temperatureApparentAvg(),
                weather.windSpeedMax(),
                weather.windGustMax(),
                weather.precipitationProbabilityMax(),
                weather.rainIntensityMax(),
                weather.uvIndexMax(),
                weather.weatherCodeMax(),
                weather.weatherCodeDescription()
        );
        dailyWeatherRepository.save(entity);
    }

    private void saveHourlyWeatherData(HourlyWeatherDTO weather) {
        HourlyWeatherEntity entity = new HourlyWeatherEntity(
                weather.location(),
                weather.name(),
                weather.date(),
                weather.hour(),
                weather.temperature(),
                weather.temperatureApparent(),
                weather.precipitationProbability(),
                weather.windSpeed(),
                weather.rainIntensity(),
                weather.windGust(),
                weather.uvIndex(),
                weather.weatherCode(),
                weather.weatherCodeDescription()

        );
        hourlyWeatherRepository.save(entity);
    }

    private String stripName(String name) {
        String[] parts = name.split(",");
        return parts[0] + ", " + parts[parts.length - 1];
    }

    public List<DailyWeatherDTO> getLocationDailyWeather(String location) {
        List<DailyWeatherEntity> weatherEntityList = dailyWeatherRepository.findByLocationOrderByTimeAsc(location);
        return weatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList();
    }

    public List<HourlyWeatherDTO> getHourlyWeatherByLocationAndDate(String location, String date) {
        LocalDate localDate = LocalDate.parse(date);
        List<HourlyWeatherEntity> weatherEntities = hourlyWeatherRepository.findByLocationAndDate(location, localDate);
        return weatherEntities.stream().map(this::convertWeatherEntityToWeather).toList();
    }

    public List<String> getTargetLocationList() {
        return targetLocationList;
    }

    public Map<String, List<DailyWeatherDTO>> getAllLocationWeather() {
        Map<String, List<DailyWeatherDTO>> result = new HashMap<>();
        for (var location : targetLocationList) {
            result.put(location, getLocationDailyWeather(location));
        }
        return result;
    }

    private DailyWeatherDTO convertWeatherEntityToWeather(DailyWeatherEntity entity) {
        return new DailyWeatherDTO(
                entity.getLocation(),
                entity.getName(),
                entity.getTime(),
                entity.getTemperatureMax(),
                entity.getTemperatureMin(),
                entity.getTemperatureApparentAvg(),
                entity.getWindSpeedMax(),
                entity.getWindGustMax(),
                entity.getPrecipitationProbabilityMax(),
                entity.getRainIntensityMax(),
                entity.getUvIndexMax(),
                entity.getWeatherCodeMax(),
                entity.getWeatherCodeDescription());
    }

    private HourlyWeatherDTO convertWeatherEntityToWeather(HourlyWeatherEntity entity) {
        return new HourlyWeatherDTO(
                entity.getLocation(),
                entity.getName(),
                entity.getDate(),
                entity.getHour(),
                entity.getTemperature(),
                entity.getTemperatureApparent(),
                entity.getPrecipitationProbability(),
                entity.getWindSpeed(),
                entity.getRainIntensity(),
                entity.getWindGust(),
                entity.getUvIndex(),
                entity.getWeatherCode(),
                entity.getWeatherCodeDescription());
    }
}
