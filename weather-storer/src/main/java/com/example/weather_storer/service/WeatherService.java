package com.example.weather_storer.service;

import com.example.core.model.DailyValues;
import com.example.core.model.DailyWeather;
import com.example.weather_storer.entity.DailyWeatherEntity;
import com.example.weather_storer.repository.DailyWeatherRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class WeatherService {
    @Autowired
    private DailyWeatherRepository dailyWeatherRepository;

    public void upsertDailyWeather(DailyWeather message) {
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
            System.out.println("saved one weather to database");
        }

    }
}
