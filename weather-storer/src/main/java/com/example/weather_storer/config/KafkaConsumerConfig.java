package com.example.weather_storer.config;

import com.example.core.model.dtos.WeatherKafkaMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    private String brokerServer;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;


    @Bean
    JsonMapperBuilderCustomizer strictDezerialization() {
        return builder -> builder.enable(
                DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES,
                DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES
        );
    }

    @Bean
    public ConsumerFactory<String, WeatherKafkaMessage> subscriptionConsumerFactory(JsonMapper jsonMapper) {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, brokerServer);
        configs.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        configs.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");


        // Use ErrorHandlingDeserializer for key and value
        configs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        configs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);

        // Specify the actual delegates
        configs.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class.getName());
        configs.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JacksonJsonDeserializer.class.getName());

        // Configure JsonDeserializer trusted packages so it can map to your record
        configs.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "*");
        configs.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, WeatherKafkaMessage.class.getName());
        configs.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return new DefaultKafkaConsumerFactory<>(
                configs,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JacksonJsonDeserializer<>(WeatherKafkaMessage.class, jsonMapper))
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, WeatherKafkaMessage> kafkaListenerContainerFactory(ConsumerFactory<String, WeatherKafkaMessage> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, WeatherKafkaMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}
