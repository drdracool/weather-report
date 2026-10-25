package com.example.weather_storer.repository;

import com.example.weather_storer.entity.WeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeatherRepository extends JpaRepository<WeatherEntity, Long> {
    List<WeatherEntity> findByCityAndIsDailyWeather(String city, boolean isDailyWeather);

    List<WeatherEntity> findByIsDailyWeather(boolean isDailyWeather);

    long deleteByNameAndTimeAndIsDailyWeather(String name, String time, boolean isDailyWeather);

    boolean existsByNameAndTimeAndIsDailyWeather(String name, String time, boolean isDailyWeather);
}
