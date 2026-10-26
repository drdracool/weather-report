package com.example.weather_storer.repository;

import com.example.weather_storer.entity.HourlyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HourlyWeatherRepository extends JpaRepository<HourlyWeatherEntity, Long> {
    List<HourlyWeatherEntity> findByCity(String city);

    boolean existsByNameAndTime(String name, String time);

    long deleteByNameAndTime(String name, String time);
}
