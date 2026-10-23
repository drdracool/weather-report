package com.example.weather_storer.repository;

import com.example.weather_storer.entity.WeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeatherRepository extends JpaRepository<WeatherEntity, Long> {
    boolean existsByNameAndTime(String name, String time);

    void deleteByNameAndTime(String name, String time);


    List<WeatherEntity> findByCityAndIsDailyWeather(String city, boolean isDailyWeather);

    List<WeatherEntity> findByIsDailyWeather(boolean isDailyWeather);

}
