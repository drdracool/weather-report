package com.example.weather_report;

import com.example.core.model.dtos.WeatherKafkaMessage;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "tomorrow.forecast.api.url=http://localhost:8089/weather",
        "tomorrow.api.key=test",
        "geoapify.api.key=test",
        "geoapify.timezone.api.url=http://localhost:8089/timezone"
})
@Testcontainers
@EnableWireMock({
        @ConfigureWireMock(port = 8089),
})
public class WeatherProducerApplicationTests {
    String LOCATION = "vienna";
    String NORMAL_KAFKA_MESSAGE = "{\"locations\":[\"vienna\"]}";
    String NORMAL_WEATHER_API_RESPONSE = "{\"timelines\":{\"hourly\":[{\"time\":\"2026-11-16T13:00:00Z\",\"values\":{\"altimeterSetting\":1009.02,\"cloudBase\":4.5,\"cloudCeiling\":5.2,\"cloudCover\":88.28,\"dewPoint\":1.6,\"evapotranspiration\":0,\"freezingRainIntensity\":0,\"humidity\":82,\"iceAccumulation\":0,\"iceAccumulationLwe\":0,\"precipitationProbability\":0,\"pressureSeaLevel\":1010.45,\"pressureSurfaceLevel\":987.96,\"rainAccumulation\":0.02,\"rainIntensity\":0,\"sleetAccumulation\":0,\"sleetAccumulationLwe\":0,\"sleetIntensity\":0,\"snowAccumulation\":0,\"snowAccumulationLwe\":0,\"snowDepth\":null,\"snowIntensity\":0,\"temperature\":4.53,\"temperatureApparent\":4.5,\"uvHealthConcern\":0,\"uvIndex\":0,\"visibility\":8,\"weatherCode\":1001,\"windDirection\":153,\"windGust\":3.9,\"windSpeed\":1.8}}],\"daily\":[{\"time\":\"2026-11-16T05:00:00Z\",\"values\":{\"altimeterSettingAvg\":1008.64,\"altimeterSettingMax\":1010.59,\"altimeterSettingMin\":1005.38,\"cloudBaseAvg\":1.57,\"cloudBaseMax\":4.5,\"cloudBaseMin\":0.07,\"cloudCeilingAvg\":2.8,\"cloudCeilingMax\":5.2,\"cloudCeilingMin\":0.1,\"cloudCoverAvg\":68.89,\"cloudCoverMax\":100,\"cloudCoverMin\":1.56,\"dewPointAvg\":2.3,\"dewPointMax\":4.1,\"dewPointMin\":0.7,\"evapotranspirationAvg\":0.004,\"evapotranspirationMax\":0.025,\"evapotranspirationMin\":0,\"evapotranspirationSum\":0.1,\"freezingRainIntensityAvg\":0,\"freezingRainIntensityMax\":0,\"freezingRainIntensityMin\":0,\"humidityAvg\":82,\"humidityMax\":92,\"humidityMin\":70,\"iceAccumulationAvg\":0,\"iceAccumulationLweAvg\":0,\"iceAccumulationLweMax\":0,\"iceAccumulationLweMin\":0,\"iceAccumulationLweSum\":0,\"iceAccumulationMax\":0,\"iceAccumulationMin\":0,\"iceAccumulationSum\":0,\"moonriseTime\":\"2026-11-16T11:40:03Z\",\"moonsetTime\":\"2026-11-16T21:25:44Z\",\"precipitationProbabilityAvg\":5.6,\"precipitationProbabilityMax\":35,\"precipitationProbabilityMin\":0,\"pressureSeaLevelAvg\":1009.73,\"pressureSeaLevelMax\":1012.42,\"pressureSeaLevelMin\":1006.07,\"pressureSurfaceLevelAvg\":986.28,\"pressureSurfaceLevelMax\":989.81,\"pressureSurfaceLevelMin\":982.24,\"rainAccumulationAvg\":7.78,\"rainAccumulationMax\":7.78,\"rainAccumulationMin\":7.78,\"rainAccumulationSum\":7.78,\"rainIntensityAvg\":0.46,\"rainIntensityMax\":5.62,\"rainIntensityMin\":0,\"sleetAccumulationAvg\":0,\"sleetAccumulationLweAvg\":0,\"sleetAccumulationLweMax\":0,\"sleetAccumulationLweMin\":0,\"sleetAccumulationLweSum\":0,\"sleetAccumulationMax\":0,\"sleetAccumulationMin\":0,\"sleetAccumulationSum\":0,\"sleetIntensityAvg\":0,\"sleetIntensityMax\":0,\"sleetIntensityMin\":0,\"snowAccumulationAvg\":0,\"snowAccumulationLweAvg\":0,\"snowAccumulationLweMax\":0,\"snowAccumulationLweMin\":0,\"snowAccumulationLweSum\":0,\"snowAccumulationMax\":0,\"snowAccumulationMin\":0,\"snowAccumulationSum\":0,\"snowDepthAvg\":null,\"snowDepthMax\":null,\"snowDepthMin\":null,\"snowDepthSum\":null,\"snowIntensityAvg\":0,\"snowIntensityMax\":0,\"snowIntensityMin\":0,\"sunriseTime\":\"2026-11-16T06:02:00Z\",\"sunsetTime\":\"2026-11-16T15:16:00Z\",\"temperatureApparentAvg\":4.6,\"temperatureApparentMax\":8.3,\"temperatureApparentMin\":-0.2,\"temperatureAvg\":5.13,\"temperatureMax\":8.31,\"temperatureMin\":2.18,\"uvHealthConcernAvg\":0,\"uvHealthConcernMax\":0,\"uvHealthConcernMin\":0,\"uvIndexAvg\":0,\"uvIndexMax\":1,\"uvIndexMin\":0,\"visibilityAvg\":11,\"visibilityMax\":16,\"visibilityMin\":3.7,\"weatherCodeAvg\":1796,\"weatherCodeMax\":1001,\"weatherCodeMin\":1001,\"windDirectionAvg\":234,\"windDirectionMax\":347,\"windDirectionMin\":117,\"windGustAvg\":4.7,\"windGustMax\":9.9,\"windGustMin\":1.8,\"windSpeedAvg\":2.3,\"windSpeedMax\":4.7,\"windSpeedMin\":1}}]},\"location\":{\"lat\":48.20835494995117,\"lon\":16.37250328063965,\"name\":\"Wien,Österreich\",\"type\":\"administrative\"}}";
    String NORMAL_TIMEZONE_API_RESPONSE = "{\"timezones\":[{\"name\":\"Europe/Vienna\"}]}";
    String BAD_WEATHER_API_RESPONSE = "{\"code\":400001,\"type\":\"InvalidQueryParameters\",\"message\":\"Theentriesprovidedasqueryparameterswerenotvalidfortherequest.Fixparametersandtryagain:'location'-failedtoquerybytheterm'viennaeswafge',tryadifferentterm\"}";

    @Container
    static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @TestConfiguration
    static class TestProducerConfig {
        @Bean("defaultRetryTopicKafkaTemplate")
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
    private ObjectMapper objectMapper;

    @Test
    void shouldSendBackWeatherDataAfterGettingNewLocation() throws Exception {
        stubFor(get("/weather").willReturn(okJson(NORMAL_WEATHER_API_RESPONSE)));
        stubFor(get("/timezone").willReturn(okJson(NORMAL_TIMEZONE_API_RESPONSE)));

        kafkaTemplate.send("weather-subscription-event", String.valueOf(UUID.randomUUID()), NORMAL_KAFKA_MESSAGE.toString());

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
        stubFor(get("/weather").willReturn(okJson(BAD_WEATHER_API_RESPONSE)));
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
