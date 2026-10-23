package com.example.weather_displayer;

import com.example.weather_displayer.model.ActivityScores;
import com.example.weather_displayer.model.FiveDayActivityScore;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherDisplayService {
    List<String> cities;
    List<FiveDayActivityScore> citiesFiveDayScores = new ArrayList<>();
    List<Integer> redFlagWeatherCodes = List.of(8000, 6000, 6001, 6200, 6201);

    public void getCityListFromStorer() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<List<String>> response = restTemplate.exchange("http://localhost:8081/cities", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        cities = response.getBody();
    }

//    public List<WeatherDTO> getAllCityDailyWeatherFromStorerAndCalculate( ){
//        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
//        ResponseEntity<List<WeatherDTO>> response = restTemplate.exchange("http://localhost:8081/getAllCityDailyWeather", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
//        });
//        List<WeatherDTO> allCityDailyWeather = response.getBody();
//        for (var city : cities) {
//            List<WeatherDTO> cityFiveDayWeather = allCityDailyWeather.stream().filter(c -> c.city().equals(city)).toList();
//            for (var dailyWeather : cityFiveDayWeather) {
//                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
//                LocalDate date = LocalDate.parse(dailyWeather.time().substring(0, 10), formatter);
//                ActivityScores dailyScore = calculateAllActivityScores(dailyWeather);
//            }
//        }
//    }
//
//    private ActivityScores calculateAllActivityScores(WeatherDTO weather) {
//        if (redFlagWeatherCodes.contains(weather.weatherCodeMax())) {
//            return new ActivityScores(0, 0, 0, 0);
//        }
//
//    }


}
