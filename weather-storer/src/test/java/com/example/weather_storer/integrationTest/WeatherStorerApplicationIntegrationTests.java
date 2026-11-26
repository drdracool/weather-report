package com.example.weather_storer.integrationTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.weather_storer.repository.DailyWeatherRepository;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.shaded.org.awaitility.Awaitility;

@SpringBootTest
@Testcontainers
@ExtendWith(MockitoExtension.class)
public class WeatherStorerApplicationIntegrationTests {
    String newLocation = "tokyo";
    String NORMAL_KAFKA_MESSAGE =
            "{\"location\":\"vienna\",\"daily\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"time\":\"2026-11-12\",\"temperatureMax\":8.85,\"temperatureMin\":5.97,\"temperatureApparentAvg\":7.5,\"windSpeedMax\":7.1,\"windGustMax\":14.6,\"precipitationProbabilityMax\":80.0,\"rainIntensityMax\":2.51,\"uvIndexMax\":1,\"weatherCodeMax\":4200,\"weatherCodeDescription\":\"LightRain\"}],\"hourly\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"date\":\"2026-11-12\",\"hour\":16,\"temperature\":7.54,\"temperatureApparent\":7.5,\"precipitationProbability\":0.0,\"windSpeed\":2.5,\"rainIntensity\":0.0,\"windGust\":5.3,\"uvIndex\":0,\"weatherCode\":1001,\"weatherCodeDescription\":\"Cloudy\"}]}";

    String BROKEN_KAFKA_MESSAGE =
            "{\"location\":\"vienna\",\"daily\":[{\"name\":\"Wien,Österreich\",\"time\":\"2026-11-12\",\"temperatureMax\":8.85,\"temperatureMin\":5.97,\"temperatureApparentAvg\":7.5,\"windSpeedMax\":7.1,\"windGustMax\":14.6,\"precipitationProbabilityMax\":80.0,\"rainIntensityMax\":2.51,\"uvIndexMax\":1,\"weatherCodeMax\":4200,\"weatherCodeDescription\":\"LightRain\"}],\"hourly\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"date\":\"2026-11-12\",\"hour\":16,\"temperature\":7.54,\"temperatureApparent\":7.5,\"precipitationProbability\":0.0,\"windSpeed\":2.5,\"rainIntensity\":0.0,\"windGust\":5.3,\"uvIndex\":0,\"weatherCode\":1001,\"weatherCodeDescription\":\"Cloudy\"}]}";

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("integration-tests-db")
                    .withUsername("sa")
                    .withPassword("sa");

    @Container static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired private DailyWeatherRepository dailyWeatherRepository;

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

    @Test
    void shouldSendBrokenMessageToDlq() {
        kafkaTemplate.send("location-weather", UUID.randomUUID().toString(), BROKEN_KAFKA_MESSAGE);

        Map<String, Object> props =
                KafkaTestUtils.consumerProps(
                        kafka.getBootstrapServers(), "dlt-test-" + UUID.randomUUID());

        try (var consumer =
                new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("location-weather-dlt"));

            ConsumerRecord<String, String> record =
                    KafkaTestUtils.getSingleRecord(
                            consumer, "location-weather-dlt", Duration.ofSeconds(20));

            assertThat(record.equals(BROKEN_KAFKA_MESSAGE));

            assertEquals(0, dailyWeatherRepository.findAll().size());
        }
    }

    @Test
    void shouldSaveWeatherDataAfterConsumingNormalKafkaMessage() {
        kafkaTemplate.send(
                "location-weather", String.valueOf(UUID.randomUUID()), NORMAL_KAFKA_MESSAGE);
        Awaitility.await()
                .atMost(Duration.ofSeconds(20))
                .pollInterval(Duration.ofMillis(200))
                .untilAsserted(() -> {
                    assertEquals(1, dailyWeatherRepository.findAll().size());
                    assertEquals(
                            "vienna", dailyWeatherRepository.findAll().getFirst().getLocation());
                });
    }
}
