package com.example.weather_producer.service;

import com.example.weather_producer.model.forcastApiModels.WeatherAPIModel;
import com.example.weather_producer.model.realtimeApiModels.RealtimeWeatherApiModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WeatherApiClient {
    private final RestClient restClient;

    @Value("${tomorrow.api.key}")
    private String apiKey;

    @Value("${tomorrow.base.api.url}")
    private String baseApiUrl;

    @Value("${tomorrow.forecast.api.url}")
    private String forecastApiUrl;

    @Value("${tomorrow.realtime.api.url}")
    private String realtimeApiUrl;

    public WeatherApiClient() {
        this.restClient = RestClient.create(baseApiUrl);
    }

    public WeatherAPIModel getDailyAndHourlyWeather(String location) {
        return restClient.get()
                .uri(forecastApiUrl, location, apiKey)
                .accept(MediaType.APPLICATION_JSON)
                .header("accept-encoding", "deflate, gzip, br")
                .retrieve()
                .onStatus(
                        status -> status.value() == 400,
                        (request, response) -> {
                            throw new IllegalArgumentException(response.getStatusText());
                        }
                )
                .body(WeatherAPIModel.class);
    }

    public RealtimeWeatherApiModel getRealtimeWeather(String location) {
        return restClient.get()
                .uri(realtimeApiUrl, location, apiKey)
                .accept(MediaType.APPLICATION_JSON)
                .header("accept-encoding", "deflate, gzip, br")
                .retrieve()
                .onStatus(
                        status -> status.value() == 400,
                        (request, response) -> {
                            throw new IllegalArgumentException(response.getStatusText());
                        }
                )
                .body(RealtimeWeatherApiModel.class);
    }


}
