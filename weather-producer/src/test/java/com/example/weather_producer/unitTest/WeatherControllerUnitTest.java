package com.example.weather_producer.unitTest;

import com.example.weather_producer.WeatherController;
import com.example.weather_producer.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class WeatherControllerUnitTest {
    String LOCATION = "vienna";

    @Mock
    private WeatherService weatherService;

    @InjectMocks
    private WeatherController weatherController;

    @Test
    void shouldReturnWeatherAPIModelWhenCallingGetWeatherForcast() {
        weatherController.getWeatherForecast(LOCATION);
        verify(weatherService, times(1)).getDailyAndHourlyWeather(LOCATION);
    }

    @Test
    void shouldReturnPreviewWeatherDataWhenCallingGetWeatherPreview() {
        weatherController.getWeatherPreview(LOCATION);
        verify(weatherService, times(1)).getWeatherPreview(LOCATION);
    }

    @Test
    void shouldReturnWeatherKafkaMessageWhenCallingInitialWeatherData() {
        weatherController.getInitialWeatherData(LOCATION, "Europe/Vienna");
        verify(weatherService, times(1)).getInitialWeatherData(LOCATION, "Europe/Vienna");
    }
}
