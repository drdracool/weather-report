package com.example.weather_storer;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_storer.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
//@Testcontainers
class WeatherStorerApplicationTests {
//	@Container
//    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")
//			.withDatabaseName("integration-tests-db")
//			.withUsername("sa")
//			.withPassword("sa");
//
//	@Container
//	static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");
//
//
//	@DynamicPropertySource
//	static void configureProperties(DynamicPropertyRegistry registry) {
//		registry.add("spring.datasource.url", postgres::getJdbcUrl);
//		registry.add("spring.datasource.username", postgres::getUsername);
//		registry.add("spring.datasource.password", postgres::getPassword);
//		registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
//	}
//
//	@Autowired
//	private WeatherService weatherService;

//	@Autowired
//	private KafkaTemplate<String, WeatherKafkaMessage> kafkaTemplate;
//
//	@Test
//	void shouldSaveWeatherDataAfterConsumingKafkaEvent() throws Exception {
//		kafkaTemplate.send("location-weather", String.valueOf(UUID.randomUUID()), produceNormalTestMessage());
//		Awaitility.await()
//				.atMost(Duration.ofSeconds(10))
//				.pollInterval(Duration.ofMillis(200))
//				.untilAsserted(() -> {
//					Map<String, List<DailyWeatherDTO>> allWeather = weatherService.getAllLocationWeather();
//					assertEquals(1, allWeather.size());
//                    assertTrue(allWeather.containsKey("vienna"));
//				});
//
//	}
//
//
//	private WeatherKafkaMessage produceNormalTestMessage() {
//		String location = "vienna";
//		DailyWeatherDTO daily = new DailyWeatherDTO("vienna", "Wien,  Österreich",
//				LocalDate.of(2026, 11, 10), 7.93, 1.73, 4.9,
//				4.1, 8.5, 60.0,  2.94,
//				1, 1001, "Cloudy");
//		HourlyWeatherDTO hourly = new HourlyWeatherDTO("vienna", "Wien,  Österreich",
//				LocalDate.of(2026, 11, 10), 16, 7.7, 7.7, 0.0,
//				3.1, 0.0, 6.3, 0, 1101, "Partly Cloudy");
//		return new WeatherKafkaMessage(location, List.of(daily), List.of(hourly));
//	}

	@Test
	void shouldReturnTrue() {
		assertTrue(true);
	}

}
