package com.example.weather_storer.service;

import com.example.core.model.*;
import com.example.weather_storer.entity.WeatherEntity;
import com.example.weather_storer.repository.WeatherRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private WeatherRepository weatherRepository;

    @Autowired
    private SubscriptionKafkaProducer subscriptionKafkaProducer;

    private final List<String> targetCityList = List.of("vienna", "shanghai", "tokyo");

    @PostConstruct
    private void initialize() {
        CityList list = new CityList(targetCityList);
        subscriptionKafkaProducer.sendMessage(list);
    }

    public void upsertDailyWeather(String key, WeatherAPIModel message) {
        String[] keyList = key.split("\\|");
        String city = keyList[0];
        String name = message.getLocation().getName();

        for (var dailyWeather : message.getTimelines().getDaily()) {
            saveWeatherData(dailyWeather, true, city, name);
        }

        for (var hourlyWeather : message.getTimelines().getHourly()) {
            saveWeatherData(hourlyWeather, false, city, name);
        }
    }

    private void saveWeatherData(WeatherObject weatherObject, boolean isDailyWeather, String city, String name) {
        if (weatherRepository.existsByNameAndTimeAndIsDailyWeather(name, weatherObject.getTime(), isDailyWeather)) {
            weatherRepository.deleteByNameAndTimeAndIsDailyWeather(name, weatherObject.getTime(), isDailyWeather);
        }
        WeatherValues actualWeatherData = weatherObject.getValues();
        WeatherEntity weather = new WeatherEntity(
                isDailyWeather,
                city,
                name,
                weatherObject.getTime(),
                actualWeatherData.getTemperatureApparentAvg(),
                actualWeatherData.getWindSpeedAvg(),
                actualWeatherData.getWindGustAvg(),
                actualWeatherData.getPrecipitationProbabilityAvg(),
                actualWeatherData.getRainIntensityAvg(),
                actualWeatherData.getUvIndexAvg(),
                actualWeatherData.getWeatherCodeMax(),
                actualWeatherData.getSunriseTime(),
                actualWeatherData.getSunsetTime()
        );
        weatherRepository.save(weather);
    }

    public List<WeatherDTO> getCityWeather(String city, boolean isDailyWeather) {
        List<WeatherEntity> weatherEntityList = weatherRepository.findByCityAndIsDailyWeather(city, isDailyWeather);
        return weatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList();
    }

    public List<String> getTargetCityList() {
        return targetCityList;
    }

    public List<WeatherDTO> getAllCityWeather(boolean isDailyWeather) {
        List<WeatherEntity> dailyWeatherEntityList = weatherRepository.findByIsDailyWeather(isDailyWeather);
        return dailyWeatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList();
    }

    private WeatherDTO convertWeatherEntityToWeather(WeatherEntity entity) {
        return new WeatherDTO(
                entity.getCity(),
                entity.getName(),
                entity.getTime(),
                entity.getTemperatureApparentAvg(),
                entity.getWindSpeedAvg(),
                entity.getWindGustAvg(),
                entity.getPrecipitationProbabilityAvg(),
                entity.getRainIntensityAvg(),
                entity.getUvIndexAvg(),
                entity.getWeatherCodeMax(),
                entity.getSunriseTime(),
                entity.getSunsetTime());
    }
}
