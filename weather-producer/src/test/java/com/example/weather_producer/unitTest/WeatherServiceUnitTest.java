package com.example.weather_producer.unitTest;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_producer.model.Location;
import com.example.weather_producer.model.TargetLocationObject;
import com.example.weather_producer.model.forcastApiModels.*;
import com.example.weather_producer.model.realtimeApiModels.RealTimeData;
import com.example.weather_producer.model.realtimeApiModels.RealTimeValue;
import com.example.weather_producer.model.realtimeApiModels.RealtimeWeatherApiModel;
import com.example.weather_producer.service.WeatherApiService;
import com.example.weather_producer.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceUnitTest {
    String LOCATION = "vienna";
    RealTimeData realTimeData = new RealTimeData("2026-11-16T16:07:00Z", new RealTimeValue(1,2,3,4,5,6,7,8,9));
    DailyWeatherObject dailyWeatherObject = new DailyWeatherObject("2026-11-16T16:07:00Z", new DailyWeatherValues("2026-11-16T16:07:00Z", "2026-11-16T16:07:00Z",1,2,3,4,5,6,7,8,1000));
    HourlyWeatherObject hourlyWeatherObject = new HourlyWeatherObject("2026-11-16T16:07:00Z", new HourlyWeatherValues(1,2,3,4,5,6,7,1000));
    LocationWeatherForcast locationWeatherForcast = new LocationWeatherForcast(List.of(dailyWeatherObject), List.of(hourlyWeatherObject));

    @Mock
    private WeatherApiService weatherApiService;

    @InjectMocks
    private WeatherService weatherService;

    @Test
    void shouldReturnPreviewWhenGettingPreview() {
        when(weatherApiService.getDailyAndHourlyWeather(LOCATION)).thenReturn(new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(weatherApiService.getTimeZone(0, 0)).thenReturn("Europe/Vienna");
        when(weatherApiService.getRealtimeWeather(LOCATION)).thenReturn(new RealtimeWeatherApiModel(realTimeData, new Location(0, 0, LOCATION)));

        PreviewWeatherData data = weatherService.getWeatherPreview(LOCATION);

        assertEquals(LOCATION, data.location());
        assertEquals("16 Mon", data.dailyPreview().getFirst().timeLabel());
        assertEquals(17, data.hourlyPreview().getFirst().hour());
    }

    @Test
    void shouldReturnWeatherKafkaMessageWhenGettingLocation() {
        when(weatherApiService.getDailyAndHourlyWeather(LOCATION)).thenReturn(new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(weatherApiService.getTimeZone(0, 0)).thenReturn("Europe/Vienna");

        WeatherKafkaMessage weatherKafkaMessage = weatherService.buildWeatherKafkaMessage(new TargetLocationObject(LOCATION));

        assertEquals(LOCATION, weatherKafkaMessage.location());
        assertEquals(17, weatherKafkaMessage.hourly().getFirst().hour());
        assertEquals("Clear, Sunny", weatherKafkaMessage.daily().getFirst().weatherCodeDescription());
    }
}
