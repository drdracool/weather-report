package com.example.weather_storer.integrationTest;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.core.model.LocationList;
import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_storer.repository.DailyWeatherRepository;
import com.example.weather_storer.repository.HourlyWeatherRepository;
import com.example.weather_storer.service.ProducerApiClient;
import com.example.weather_storer.service.SubscriptionKafkaProducer;
import com.example.weather_storer.service.WeatherService;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
public class WeatherServiceIntegrationTests extends BaseIntegrationTest {
    String newLocation = "tokyo";
    String newZoneId = "Asia/Tokyo";

    DailyWeatherDTO dailyWeatherDTO =
            new DailyWeatherDTO(
                    newLocation,
                    newLocation,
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
    HourlyWeatherDTO hourlyWeatherDTO =
            new HourlyWeatherDTO(
                    newLocation,
                    newLocation,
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
    WeatherKafkaMessage weatherKafkaMessage =
            new WeatherKafkaMessage(
                    newLocation, List.of(dailyWeatherDTO), List.of(hourlyWeatherDTO));

    @MockitoBean private SubscriptionKafkaProducer subscriptionKafkaProducer;

    @Autowired private DailyWeatherRepository dailyWeatherRepository;

    @Autowired private HourlyWeatherRepository hourlyWeatherRepository;

    @MockitoBean private ProducerApiClient producerApiClient;

    @Autowired private WeatherService weatherService;

    @Test
    void shouldSendMessageAndRequestWeatherWhenAddingNewLocation() {
        when(producerApiClient.getInitialWeatherData(newLocation, newZoneId))
                .thenReturn(weatherKafkaMessage);
        assertEquals(1, weatherService.getTargetLocationList().size());

        List<DailyWeatherDTO> dailyWeatherDTOS =
                weatherService.addNewLocation(newLocation, newZoneId);

        verify(subscriptionKafkaProducer).sendMessage(new LocationList(List.of(newLocation)));

        await().pollInterval(Duration.ofSeconds(3))
                .atMost(10, SECONDS)
                .untilAsserted(() -> {
                    assertEquals(1, dailyWeatherRepository.count());
                    assertEquals(1, hourlyWeatherRepository.count());
                    assertEquals(2, weatherService.getTargetLocationList().size());
                    assertEquals(newLocation, dailyWeatherDTOS.getFirst().location());
                });
    }
}
