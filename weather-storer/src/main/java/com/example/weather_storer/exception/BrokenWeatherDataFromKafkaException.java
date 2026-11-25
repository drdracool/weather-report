package com.example.weather_storer.exception;

public class BrokenWeatherDataFromKafkaException extends RuntimeException {
    private String message;

    public BrokenWeatherDataFromKafkaException() {}

    public BrokenWeatherDataFromKafkaException(String msg) {
        super(msg);
        this.message = msg;
    }
}
