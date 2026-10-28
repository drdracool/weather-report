package com.example.weather_storer.repository;

import com.example.weather_storer.entity.HourlyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HourlyWeatherRepository extends JpaRepository<HourlyWeatherEntity, Long> {
    void deleteByCity(String city);

    List<HourlyWeatherEntity> findByCityAndLocalDate(String city, String localDate);
}
