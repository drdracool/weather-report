package com.example.weather_storer.repository;

import com.example.weather_storer.entity.HourlyWeatherEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HourlyWeatherRepository extends JpaRepository<HourlyWeatherEntity, Long> {
    void deleteByLocation(String location);

    List<HourlyWeatherEntity> findByLocationAndDate(String location, LocalDate date);

    boolean existsByLocation(String location);
}
