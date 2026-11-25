package com.example.weather_storer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAutoConfiguration
public class WeatherStorerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherStorerApplication.class, args);
    }
}
