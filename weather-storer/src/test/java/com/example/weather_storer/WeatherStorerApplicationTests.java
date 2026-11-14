package com.example.weather_storer;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.WeatherKafkaMessage;
import com.example.weather_storer.repository.DailyWeatherRepository;
import com.example.weather_storer.service.WeatherService;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.backoff.FixedBackOff;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.shaded.org.awaitility.Awaitility;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.exc.MismatchedInputException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;


@SpringBootTest
@Testcontainers
class WeatherStorerApplicationTests {
	String NORMAL_KAFKA_MESSAGE="{\"location\":\"vienna\",\"daily\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"time\":\"2026-11-12\",\"temperatureMax\":8.85,\"temperatureMin\":5.97,\"temperatureApparentAvg\":7.5,\"windSpeedMax\":7.1,\"windGustMax\":14.6,\"precipitationProbabilityMax\":80.0,\"rainIntensityMax\":2.51,\"uvIndexMax\":1,\"weatherCodeMax\":4200,\"weatherCodeDescription\":\"LightRain\"}],\"hourly\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"date\":\"2026-11-12\",\"hour\":16,\"temperature\":7.54,\"temperatureApparent\":7.5,\"precipitationProbability\":0.0,\"windSpeed\":2.5,\"rainIntensity\":0.0,\"windGust\":5.3,\"uvIndex\":0,\"weatherCode\":1001,\"weatherCodeDescription\":\"Cloudy\"}]}";
	String BROKEN_KAFKA_MESSAGE="{\"location\":\"vienna\",\"daily\":[{\"name\":\"Wien,Österreich\",\"time\":\"2026-11-12\",\"temperatureMax\":8.85,\"temperatureMin\":5.97,\"temperatureApparentAvg\":7.5,\"windSpeedMax\":7.1,\"windGustMax\":14.6,\"precipitationProbabilityMax\":80.0,\"rainIntensityMax\":2.51,\"uvIndexMax\":1,\"weatherCodeMax\":4200,\"weatherCodeDescription\":\"LightRain\"}],\"hourly\":[{\"location\":\"vienna\",\"name\":\"Wien,Österreich\",\"date\":\"2026-11-12\",\"hour\":16,\"temperature\":7.54,\"temperatureApparent\":7.5,\"precipitationProbability\":0.0,\"windSpeed\":2.5,\"rainIntensity\":0.0,\"windGust\":5.3,\"uvIndex\":0,\"weatherCode\":1001,\"weatherCodeDescription\":\"Cloudy\"}]}";

	@Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")
			.withDatabaseName("integration-tests-db")
			.withUsername("sa")
			.withPassword("sa");

	@Container
	static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");


	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
		registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
	}

	@TestConfiguration
	static class TestProducerConfig {

		@Bean
		KafkaTemplate<String, String> weatherTestKafkaTemplate(
				@Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {
			Map<String, Object> props = new HashMap<>();
			props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
			props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
			props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
			return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(props));
		}
	}

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private DailyWeatherRepository dailyWeatherRepository;

	@Test
	void shouldSaveWeatherDataAfterConsumingNormalKafkaMessage() throws Exception {
		kafkaTemplate.send("location-weather", String.valueOf(UUID.randomUUID()), NORMAL_KAFKA_MESSAGE);
		Awaitility.await()
				.atMost(Duration.ofSeconds(10))
				.pollInterval(Duration.ofMillis(200))
				.untilAsserted(() -> {
					assertEquals(1, dailyWeatherRepository.findAll().size());
					assertEquals("vienna", dailyWeatherRepository.findAll().getFirst().getLocation());
				});

	}

	@Test
	void shouldSendBrokenMessageToDlq() {
		kafkaTemplate.send("location-weather", UUID.randomUUID().toString(), BROKEN_KAFKA_MESSAGE);

		Map<String, Object> props = KafkaTestUtils.consumerProps(
                kafka.getBootstrapServers(), "dlt-test-" + UUID.randomUUID());

		try (var consumer = new KafkaConsumer<>(props, new StringDeserializer(), new ByteArrayDeserializer())) {
			consumer.subscribe(List.of("location-weather-dlt"));

			ConsumerRecord<String, byte[]> record = KafkaTestUtils.getSingleRecord(
					consumer, "location-weather-dlt", Duration.ofSeconds(10));

			assertThat(new String(record.value(), StandardCharsets.UTF_8))
					.isEqualTo(BROKEN_KAFKA_MESSAGE);

			assertEquals(0, dailyWeatherRepository.findAll().size());
		}
	}


}
