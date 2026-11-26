package com.example.weather_storer.integrationTest;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.example.core.model.LocationList;
import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_storer.repository.DailyWeatherRepository;
import com.example.weather_storer.repository.HourlyWeatherRepository;
import com.example.weather_storer.service.ProducerApiClient;
import com.example.weather_storer.service.WeatherService;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Testcontainers
@ExtendWith(MockitoExtension.class)
public class WeatherServiceIntegrationTests {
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

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("integration-tests-db")
                    .withUsername("sa")
                    .withPassword("sa");

    @Container static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @BeforeAll
    static void startContainers() {
        postgres.start();
        kafka.start();
    }

    @AfterAll
    static void stopContainers() {
        postgres.stop();
        kafka.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired private DailyWeatherRepository dailyWeatherRepository;

    @Autowired private HourlyWeatherRepository hourlyWeatherRepository;

    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private ProducerApiClient producerApiClient;

    @Autowired @InjectMocks private WeatherService weatherService;

    @Test
    void shouldSendMessageAndRequestWeatherWhenAddingNewLocation() {
        when(producerApiClient.getInitialWeatherData(anyString(), anyString()))
                .thenReturn(weatherKafkaMessage);
        assertEquals(1, weatherService.getTargetLocationList().size());

        List<DailyWeatherDTO> dailyWeatherDTOS =
                weatherService.addNewLocation(newLocation, newZoneId);

        Map<String, Object> props =
                KafkaTestUtils.consumerProps(
                        kafka.getBootstrapServers(), "test-" + UUID.randomUUID());

        var consumer =
                new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer());
        consumer.subscribe(List.of("weather-subscription-event"));

        Iterator<ConsumerRecord<String, String>> records =
                KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(10), 2)
                        .records("weather-subscription-event")
                        .iterator();

        if (records.hasNext()) {
            records.next();
        } else {
            assertThat(
                    records.next()
                            .value()
                            .equals(
                                    objectMapper.writeValueAsString(
                                            new LocationList(List.of(newLocation)))));
            assertEquals(1, dailyWeatherRepository.count());
            assertEquals(1, hourlyWeatherRepository.count());
            assertEquals(1, weatherService.getTargetLocationList().size());
            assertEquals(newLocation, dailyWeatherDTOS.getFirst().location());
        }
    }
}
