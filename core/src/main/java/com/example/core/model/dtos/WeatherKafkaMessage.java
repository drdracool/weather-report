package com.example.core.model.dtos;

import java.util.List;

public record WeatherKafkaMessage(
        String location, List<DailyWeatherDTO> daily, List<HourlyWeatherDTO> hourly) {}
