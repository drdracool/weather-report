package com.example.weather_storer.repository;

import com.example.weather_storer.entity.HourlyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HourlyWeatherRepository extends JpaRepository<HourlyWeatherEntity, Long> {
    void deleteByLocation(String location);

    List<HourlyWeatherEntity> findByLocationAndLocalDate(String location, String localDate);
}
