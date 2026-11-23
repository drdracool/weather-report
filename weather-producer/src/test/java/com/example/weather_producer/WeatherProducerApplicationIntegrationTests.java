package com.example.weather_producer;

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
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import scala.Product;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest(properties = {
        "tomorrow.base.api.url=.",
        "tomorrow.forecast.api.url=/weather",
        "tomorrow.api.key=test",
        "geoapify.api.key=test",
        "geoapify.timezone.api.url=.",
//        "kafka.bootstrap-servers=localhost:32825"
})
@ExtendWith(MockitoExtension.class)
public class WeatherProducerApplicationIntegrationTests {
    String LOCATION = "vienna";
    String NORMAL_KAFKA_MESSAGE = "{\"locations\":[\"vienna\"]}";
    String NORMAL_TIMEZONE_API_RESPONSE = "{\"timezones\":[{\"name\":\"Europe/Vienna\"}]}";

    RealTimeData realTimeData = new RealTimeData("2026-11-16T16:07:00Z", new RealTimeValue(1,2,3,4,5,6,7,8,9));
    DailyWeatherObject dailyWeatherObject = new DailyWeatherObject("2026-11-16T16:07:00Z", new DailyWeatherValues("2026-11-16T16:07:00Z", "2026-11-16T16:07:00Z",1,2,3,4,5,6,7,8,1000));
    HourlyWeatherObject hourlyWeatherObject = new HourlyWeatherObject("2026-11-16T16:07:00Z", new HourlyWeatherValues(1,2,3,4,5,6,7,1000));
    LocationWeatherForcast locationWeatherForcast = new LocationWeatherForcast(List.of(dailyWeatherObject), List.of(hourlyWeatherObject));
    GeoApiResponse geoApiResponse = new GeoApiResponse(List.of(new TimeZone("Europe/Vienna")));


    @Container
    static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }
//
//    @TestConfiguration
//    static class TestProducerConfig {
//        @Bean("weatherTestKafkaTemplate")
//        KafkaTemplate<String, String> weatherTestKafkaTemplate(
//                @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {
//            Map<String, Object> props = new HashMap<>();
//            props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
//            props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//            props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//            return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(props));
//        }
//    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private WeatherApiClient weatherApiClient;

    @Mock
    private GeoApiClient geoApiClient;


    private WeatherService weatherServiceMock;

    @Autowired
    @InjectMocks
    private WeatherService weatherService;

    @Test
    void shouldUpdateTargetLocationListAfterGettingNewLocation() {
        kafkaTemplate.send("weather-subscription-event", String.valueOf(UUID.randomUUID()), NORMAL_KAFKA_MESSAGE);

        await()
                .pollInterval(Duration.ofSeconds(3))
                .atMost(10, SECONDS)
                .untilAsserted(() -> {
                    assertThat(weatherService.getTargetLocationList().size()).isEqualTo(1);
                    assertThat(weatherService.getTargetLocationList().getFirst().getLocation()).isEqualTo(LOCATION);
                });
    }

    @Test
    void shouldSendToKafkaTopicWhenScheduledTaskIsTriggered() {
        when(weatherApiClient.getDailyAndHourlyWeather(LOCATION)).thenReturn(new WeatherAPIModel(locationWeatherForcast, new Location(0, 0, "vienna")));
        when(geoApiClient.getTimeZone(0, 0)).thenReturn(geoApiResponse);
//        when(weatherApiClient.getRealtimeWeather(LOCATION)).thenReturn(new RealtimeWeatherApiModel(realTimeData, new Location(0, 0, LOCATION)));

        weatherService.handleNewLocationList(List.of(LOCATION));
        weatherService.sendWeatherMessage();

        Map<String, Object> props = KafkaTestUtils.consumerProps(
        kafka.getBootstrapServers(), "test-" + UUID.randomUUID());

        try (var consumer = new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("location-weather"));

            ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(
                    consumer, "location-weather", Duration.ofSeconds(10));
            WeatherKafkaMessage weatherKafkaMessage = objectMapper.readValue(record.value(), WeatherKafkaMessage.class);
            assertThat(weatherKafkaMessage.location().equals(LOCATION));
        }
    }

    @Test
    void shouldSendToDlqWhenLocationNotExist() {

        stubFor(get("/weather").willReturn(aResponse().withStatus(400)));
        stubFor(get("/timezone").willReturn(okJson(NORMAL_TIMEZONE_API_RESPONSE)));

        kafkaTemplate.send("weather-subscription-event", String.valueOf(UUID.randomUUID()), NORMAL_KAFKA_MESSAGE.toString());

        Map<String, Object> props = KafkaTestUtils.consumerProps(
                kafka.getBootstrapServers(), "dlt-test-" + UUID.randomUUID());

        try (var consumer = new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("weather-subscription-event-dlt"));

            ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(
                    consumer, "weather-subscription-event-dlt", Duration.ofSeconds(10));

            assertThat(record.equals(NORMAL_KAFKA_MESSAGE));
        }
    }

}
