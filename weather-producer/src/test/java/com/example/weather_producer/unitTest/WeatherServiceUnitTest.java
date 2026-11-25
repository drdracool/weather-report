package com.example.weather_producer.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_producer.model.Location;
import com.example.weather_producer.model.TargetLocationObject;
import com.example.weather_producer.model.forcastApiModels.*;
import com.example.weather_producer.model.geoApiModels.GeoApiResponse;
import com.example.weather_producer.model.geoApiModels.TimeZone;
import com.example.weather_producer.model.realtimeApiModels.RealTimeData;
import com.example.weather_producer.model.realtimeApiModels.RealTimeValue;
import com.example.weather_producer.model.realtimeApiModels.RealtimeWeatherApiModel;
import com.example.weather_producer.service.GeoApiClient;
import com.example.weather_producer.service.WeatherApiClient;
import com.example.weather_producer.service.WeatherService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceUnitTest {
    String LOCATION = "vienna";
    RealTimeData realTimeData =
            new RealTimeData("2026-11-16T16:07:00Z", new RealTimeValue(1, 2, 3, 4, 5, 6, 7, 8, 9));
    DailyWeatherObject dailyWeatherObject =
            new DailyWeatherObject(
                    "2026-11-16T16:07:00Z",
                    new DailyWeatherValues(
                            "2026-11-16T16:07:00Z",
                            "2026-11-16T16:07:00Z",
                            1,
                            2,
                            3,
                            4,
                            5,
                            6,
                            7,
                            8,
                            1000));
    HourlyWeatherObject hourlyWeatherObject =
            new HourlyWeatherObject(
                    "2026-11-16T16:07:00Z", new HourlyWeatherValues(1, 2, 3, 4, 5, 6, 7, 1000));
    LocationWeatherForcast locationWeatherForcast =
            new LocationWeatherForcast(List.of(dailyWeatherObject), List.of(hourlyWeatherObject));
    GeoApiResponse geoApiResponse = new GeoApiResponse(List.of(new TimeZone("Europe/Vienna")));

    @Mock private WeatherApiClient weatherApiClient;

    @Mock private GeoApiClient geoApiClient;

    @InjectMocks private WeatherService weatherService;

    @Test
    void shouldReturnPreviewWhenGettingPreview() {
        when(weatherApiClient.getDailyAndHourlyWeather(LOCATION))
                .thenReturn(
                        new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(geoApiClient.getTimeZone(0, 0)).thenReturn(geoApiResponse);
        when(weatherApiClient.getRealtimeWeather(LOCATION))
                .thenReturn(
                        new RealtimeWeatherApiModel(realTimeData, new Location(0, 0, LOCATION)));

        PreviewWeatherData data = weatherService.getWeatherPreview(LOCATION);

        assertEquals(LOCATION, data.location());
        assertEquals("16 Mon", data.dailyPreview().getFirst().timeLabel());
        assertEquals(17, data.hourlyPreview().getFirst().hour());
    }

    @Test
    void shouldReturnWeatherKafkaMessageWhenGettingLocation() {
        when(weatherApiClient.getDailyAndHourlyWeather(LOCATION))
                .thenReturn(
                        new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(geoApiClient.getTimeZone(0, 0)).thenReturn(geoApiResponse);

        WeatherKafkaMessage weatherKafkaMessage =
                weatherService.buildWeatherKafkaMessage(new TargetLocationObject(LOCATION));

        assertEquals(LOCATION, weatherKafkaMessage.location());
        assertEquals(17, weatherKafkaMessage.hourly().getFirst().hour());
        assertEquals(
                "Clear, Sunny", weatherKafkaMessage.daily().getFirst().weatherCodeDescription());
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '=',
            textBlock =
                    """
                    0=Unknown
                    1000=Clear, Sunny
                    1100=Mostly Clear
                    1101=Partly Cloudy
                    1102=Mostly Cloudy
                    1001=Cloudy
                    2000=Fog
                    2100=Light Fog
                    4000=Drizzle
                    4001=Rain
                    4200=Light Rain
                    4201=Heavy Rain
                    5000=Snow
                    5001=Flurries
                    5100=Light Snow
                    5101=Heavy Snow
                    6000=Freezing Drizzle
                    6001=Freezing Rain
                    6200=Light Freezing Rain
                    6201=Heavy Freezing Rain
                    7000=Ice Pellets
                    7101=Heavy Ice Pellets
                    7102=Light Ice Pellets
                    8000=Thunderstorm
                    10000=Unknown
                    """)
    void shouldReturnCorrespondingWeatherCodeDescription(int input, String expected) {
        dailyWeatherObject.getValues().setWeatherCodeMax(input);
        LocationWeatherForcast locationWeatherForcast =
                new LocationWeatherForcast(
                        List.of(dailyWeatherObject), List.of(hourlyWeatherObject));
        when(weatherApiClient.getDailyAndHourlyWeather(LOCATION))
                .thenReturn(
                        new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(geoApiClient.getTimeZone(0, 0)).thenReturn(geoApiResponse);
        WeatherKafkaMessage weatherKafkaMessage =
                weatherService.buildWeatherKafkaMessage(new TargetLocationObject(LOCATION));
        assertEquals(expected, weatherKafkaMessage.daily().getFirst().weatherCodeDescription());
    }
}
