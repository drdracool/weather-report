package com.example.weather_storer.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.weather_storer.entity.DailyWeatherEntity;
import com.example.weather_storer.entity.HourlyWeatherEntity;
import com.example.weather_storer.repository.DailyWeatherRepository;
import com.example.weather_storer.repository.HourlyWeatherRepository;
import com.example.weather_storer.service.WeatherService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceUnitTest {
    String LOCATION = "vienna";
    DailyWeatherEntity dailyWeatherEntity =
            new DailyWeatherEntity(
                    LOCATION,
                    LOCATION,
                    LocalDate.now(),
                    2,
                    1,
                    3,
                    4,
                    1,
                    1,
                    1,
                    2,
                    1001,
                    "Clear, Sunny");
    HourlyWeatherEntity hourlyWeatherEntity =
            new HourlyWeatherEntity(
                    LOCATION,
                    LOCATION,
                    LocalDate.now(),
                    2,
                    3,
                    4,
                    1,
                    4,
                    2,
                    3,
                    3,
                    1001,
                    "Clear, Sunny");

    @Mock private DailyWeatherRepository dailyWeatherRepository;

    @Mock private HourlyWeatherRepository hourlyWeatherRepository;

    @InjectMocks private WeatherService weatherService;

    @Test
    void shouldDeleteLocationWhenDeletingLocation() {
        weatherService.getTargetLocationList().add(LOCATION);
        dailyWeatherRepository.save(dailyWeatherEntity);
        hourlyWeatherRepository.save(hourlyWeatherEntity);

        weatherService.deleteLocation(LOCATION);

        assertEquals(0, weatherService.getTargetLocationList().size());
        assertEquals(0, dailyWeatherRepository.count());
        assertEquals(0, hourlyWeatherRepository.count());
    }

    @Test
    void shouldReturnAllLocationWeatherWhenRequestingAllLocationWeather() {
        weatherService.getTargetLocationList().add(LOCATION);
        dailyWeatherRepository.save(dailyWeatherEntity);
        hourlyWeatherRepository.save(hourlyWeatherEntity);

        Map<String, List<DailyWeatherDTO>> result = weatherService.getAllLocationWeather();

        assertEquals(1, result.size());
        assertTrue(result.containsKey(LOCATION));
    }
}
