package com.example.weather_storer.service;

import com.example.core.model.*;
import com.example.core.model.apiModels.*;
import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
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
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private DailyWeatherRepository dailyWeatherRepository;

    @Autowired
    private HourlyWeatherRepository hourlyWeatherRepository;

    @Autowired
    private SubscriptionKafkaProducer subscriptionKafkaProducer;

    private final List<String> targetLocationList = List.of("vienna", "shanghai", "tokyo");

    @PostConstruct
    private void initialize() {
        LocationList list = new LocationList(targetLocationList);
        subscriptionKafkaProducer.sendMessage(list);
    }

    public void upsertWeather(String key, WeatherAPIModel message) {
        String[] keyList = key.split("\\|");
        String location = keyList[0];
        String name = message.getLocation().getName();

        dailyWeatherRepository.deleteByLocation(location);
        for (var dailyWeather : message.getTimelines().getDaily()) {
            saveDailyWeatherData(dailyWeather, location, name);
        }

        hourlyWeatherRepository.deleteByLocation(location);
        for (var hourlyWeather : message.getTimelines().getHourly()) {
            saveHourlyWeatherData(hourlyWeather, location, name);
        }
    }

    public Optional<WeatherAPIModel> searchLocation(String location) {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("location", location);
        ResponseEntity<Optional<WeatherAPIModel>> response = restTemplate.exchange("http://localhost:8080/searchLocation", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {
        });
        return response.getBody();
    }

    private void saveDailyWeatherData(DailyWeatherObject weatherObject, String location, String name) {
        DailyWeatherValues actualWeatherData = weatherObject.getValues();
        DailyWeatherEntity weather = new DailyWeatherEntity(
                location,
                stripName(name),
                weatherObject.getTime(),
                actualWeatherData.getTemperatureApparentAvg(),
                actualWeatherData.getWindSpeedMax(),
                actualWeatherData.getWindGustMax(),
                actualWeatherData.getPrecipitationProbabilityMax(),
                actualWeatherData.getRainIntensityMax(),
                actualWeatherData.getUvIndexMax(),
                actualWeatherData.getWeatherCodeMax()
        );
        dailyWeatherRepository.save(weather);
    }

    private void saveHourlyWeatherData(HourlyWeatherObject weatherObject, String location, String name) {
        String localDate = weatherObject.getTime().substring(0, 10);
        int hour = Integer.parseInt(weatherObject.getTime().substring(11, 13));
        HourlyWeatherValues actualWeatherData = weatherObject.getValues();

        HourlyWeatherEntity weather = new HourlyWeatherEntity(
                location,
                stripName(name),
                localDate,
                hour,
                actualWeatherData.getTemperatureApparent(),
                actualWeatherData.getPrecipitationProbability(),
                actualWeatherData.getWindSpeed(),
                actualWeatherData.getRainIntensity(),
                actualWeatherData.getWindGust(),
                actualWeatherData.getUvIndex(),
                actualWeatherData.getWeatherCode()
        );
        hourlyWeatherRepository.save(weather);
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
        List<HourlyWeatherEntity> weatherEntities = hourlyWeatherRepository.findByLocationAndLocalDate(location, date);
        return weatherEntities.stream().filter(hourlyWeatherEntity -> hourlyWeatherEntity.getHour() >= 6 && hourlyWeatherEntity.getHour() <= 23).map(this::convertWeatherEntityToWeather).toList();
    }

    public List<String> getTargetLocationList() {
        return targetLocationList;
    }

    public Map<String, List<DailyWeatherDTO>> getAllLocationWeather() {
        Map<String, List<DailyWeatherDTO>> result = new HashMap<>();
        for (var location : targetLocationList) {
            List<DailyWeatherEntity> dailyWeatherEntityList = dailyWeatherRepository.findByLocationOrderByTimeAsc(location);
            result.put(location, dailyWeatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList());
        }
        return result;
    }

    private DailyWeatherDTO convertWeatherEntityToWeather(DailyWeatherEntity entity) {
        return new DailyWeatherDTO(
                entity.getLocation(),
                entity.getName(),
                entity.getTime(),
                entity.getTemperatureApparentAvg(),
                entity.getWindSpeedMax(),
                entity.getWindGustMax(),
                entity.getPrecipitationProbabilityMax(),
                entity.getRainIntensityMax(),
                entity.getUvIndexMax(),
                entity.getWeatherCodeMax());
    }

    private HourlyWeatherDTO convertWeatherEntityToWeather(HourlyWeatherEntity entity) {
        return new HourlyWeatherDTO(
                entity.getLocation(),
                entity.getName(),
                entity.getLocalDate(),
                entity.getHour(),
                entity.getTemperatureApparent(),
                entity.getPrecipitationProbability(),
                entity.getWindSpeed(),
                entity.getRainIntensity(),
                entity.getWindGust(),
                entity.getUvIndex(),
                entity.getWeatherCode());
    }
}
