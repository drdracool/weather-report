package com.example.weather_storer.repository;

import com.example.weather_storer.entity.DailyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DailyWeatherRepository extends JpaRepository<DailyWeatherEntity, Long> {
    long deleteByLocation(String location);

    List<DailyWeatherEntity> findByLocationOrderByTimeAsc(String location);

}
