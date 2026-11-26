package com.example.weather_storer.repository;

import com.example.weather_storer.entity.DailyWeatherEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyWeatherRepository extends JpaRepository<DailyWeatherEntity, Long> {
    void deleteByLocation(String location);

    List<DailyWeatherEntity> findByLocationOrderByTimeAsc(String location);

    boolean existsByLocation(String location);
}
