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
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private DailyWeatherRepository dailyWeatherRepository;

    @Autowired
    private HourlyWeatherRepository hourlyWeatherRepository;

    @Autowired
    private SubscriptionKafkaProducer subscriptionKafkaProducer;

    private final List<String> targetCityList = List.of("vienna", "shanghai", "tokyo");

    @PostConstruct
    private void initialize() {
        CityList list = new CityList(targetCityList);
        subscriptionKafkaProducer.sendMessage(list);
    }

    public void upsertWeather(String key, WeatherAPIModel message) {
        String[] keyList = key.split("\\|");
        String city = keyList[0];
        String name = message.getLocation().getName();

        dailyWeatherRepository.deleteByCity(city);
        for (var dailyWeather : message.getTimelines().getDaily()) {
            saveDailyWeatherData(dailyWeather, city, name);
        }

        hourlyWeatherRepository.deleteByCity(city);
        for (var hourlyWeather : message.getTimelines().getHourly()) {
            saveHourlyWeatherData(hourlyWeather, city, name);
        }
    }

    private void saveDailyWeatherData(DailyWeatherObject weatherObject, String city, String name) {
        DailyWeatherValues actualWeatherData = weatherObject.getValues();
        DailyWeatherEntity weather = new DailyWeatherEntity(
                city,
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

    private void saveHourlyWeatherData(HourlyWeatherObject weatherObject, String city, String name) {
        String localDate = weatherObject.getTime().substring(0, 10);
        int hour = Integer.parseInt(weatherObject.getTime().substring(11, 13));
        HourlyWeatherValues actualWeatherData = weatherObject.getValues();

        HourlyWeatherEntity weather = new HourlyWeatherEntity(
                city,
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

    public List<DailyWeatherDTO> getCityDailyWeather(String city) {
        List<DailyWeatherEntity> weatherEntityList = dailyWeatherRepository.findByCityOrderByTimeAsc(city);
        return weatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList();
    }

    public List<HourlyWeatherDTO> getHourlyWeatherByCityAndDate(String city, String date) {
        List<HourlyWeatherEntity> weatherEntities = hourlyWeatherRepository.findByCityAndLocalDate(city, date);
        return weatherEntities.stream().filter(hourlyWeatherEntity -> hourlyWeatherEntity.getHour() >= 6 && hourlyWeatherEntity.getHour() <= 23).map(this::convertWeatherEntityToWeather).toList();
    }

    public List<String> getTargetCityList() {
        return targetCityList;
    }

    public Map<String, List<DailyWeatherDTO>> getAllCityWeather() {
        Map<String, List<DailyWeatherDTO>> result = new HashMap<>();
        for (var city : targetCityList) {
            List<DailyWeatherEntity> dailyWeatherEntityList = dailyWeatherRepository.findByCityOrderByTimeAsc(city);
            result.put(city, dailyWeatherEntityList.stream().map(this::convertWeatherEntityToWeather).toList());
        }
        return result;
    }

    private DailyWeatherDTO convertWeatherEntityToWeather(DailyWeatherEntity entity) {
        return new DailyWeatherDTO(
                entity.getCity(),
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
                entity.getCity(),
                entity.getName(),
                entity.getLocalDate(),
                entity.getHour(),
                entity.getTemperatureApparent(),
                entity.getWindSpeed(),
                entity.getWindGust(),
                entity.getPrecipitationProbability(),
                entity.getRainIntensity(),
                entity.getUvIndex(),
                entity.getWeatherCode());
    }
}
