package com.example.weather_storer.repository;

import com.example.weather_storer.entity.DailyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DailyWeatherRepository extends JpaRepository<DailyWeatherEntity, Long> {
    boolean existsByNameAndTime(String name, String time);

    long deleteByNameAndTime(String name, String time);

    List<DailyWeatherEntity> findByCityOrderByTimeAsc(String city);

}
