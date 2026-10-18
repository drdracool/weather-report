package com.example.weather_storer.repository;

import com.example.weather_storer.entity.DailyWeatherEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyWeatherRepository extends JpaRepository<DailyWeatherEntity, Long> {

    DailyWeatherEntity findByName(String name);

    boolean existsByNameAndTime(String name, String time);

    void deleteByNameAndTime(String name, String time);


}
