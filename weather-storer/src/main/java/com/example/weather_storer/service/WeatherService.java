package com.example.weather_storer.service;

import com.example.core.model.DailyValues;
import com.example.core.model.DailyWeatherAPIModel;
import com.example.core.model.DailyWeatherDTO;
import com.example.weather_storer.entity.DailyWeatherEntity;
import com.example.weather_storer.repository.DailyWeatherRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private DailyWeatherRepository dailyWeatherRepository;

    public void upsertDailyWeather(DailyWeatherAPIModel message) {
        String city = message.getLocation().getName();

        for (var dailyWeather : message.getTimelines().getDaily()) {
            if (dailyWeatherRepository.existsByNameAndTime(city, dailyWeather.getTime())) {
                dailyWeatherRepository.deleteByNameAndTime(city, dailyWeather.getTime());
            }
            DailyValues actualWeatherData = dailyWeather.getValues();
            DailyWeatherEntity weather = new DailyWeatherEntity(
                    city,
                    dailyWeather.getTime(),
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
            dailyWeatherRepository.save(weather);
        }
    }

    public List<DailyWeatherDTO> getDailyWeather(String city) {
        List<DailyWeatherEntity> dailyWeatherEntityList = dailyWeatherRepository.findByName(city);
        return dailyWeatherEntityList.stream().map(this::convertDailyWeatherEntityToDailyWeather).toList();
    }

    private DailyWeatherDTO convertDailyWeatherEntityToDailyWeather(DailyWeatherEntity entity) {
        return new DailyWeatherDTO(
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
