package com.example.weather_displayer;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.weather_displayer.model.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
public class WeatherCalculationService {
    RatingSystem ratingSystem;
    List<String> cities;
    List<cityFiveDayScore> citiesFiveDayScores = new ArrayList<>();

    public WeatherCalculationService(ResourceLoader resourceLoader) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        ratingSystem = objectMapper.readValue(resourceLoader.getResource("classpath:weather-rating-system.json").getFile(), RatingSystem.class);
        getCityListFromStorer();
        getAllCityDailyWeatherFromStorerAndCalculate();
    }

    private void getCityListFromStorer() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<List<String>> response = restTemplate.exchange("http://localhost:8081/cities", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        cities = response.getBody();
    }

    public void getAllCityDailyWeatherFromStorerAndCalculate(){
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<List<DailyWeatherDTO>> response = restTemplate.exchange("http://localhost:8081/getAllCityDailyWeather", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        List<DailyWeatherDTO> allCityDailyWeather = response.getBody();
        assert allCityDailyWeather != null;
        for (var city : cities) {
            HashMap<LocalDate, ActivityScores> dailyActivityScores = new HashMap<>();
            List<DailyWeatherDTO> cityFiveDayWeather = allCityDailyWeather.stream().filter(c -> c.city().equals(city)).toList();
            for (var dailyWeather : cityFiveDayWeather) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate date = LocalDate.parse(dailyWeather.time().substring(0, 10), formatter);
                System.out.println("date: " + date);
                ActivityScores dailyScore = calculateAllActivityScores(dailyWeather);
                dailyActivityScores.put(date, dailyScore);
            }
            cityFiveDayScore cityFiveDayScore = new cityFiveDayScore(city, cityFiveDayWeather.getFirst().name(), dailyActivityScores);
            citiesFiveDayScores.add(cityFiveDayScore);
        }
    }

    private ActivityScores calculateAllActivityScores(DailyWeatherDTO weather) {
        ActivityScores activityScores = new ActivityScores(0, 0, 0, 0);
        if (weather.weatherCodeMax() > 4200) {
            // Anything more than light rain
            return activityScores;
        } else if (weather.weatherCodeMax() > 2100) {
            // anything more than light fog
            calculateWalkingScore(weather, activityScores);
            return activityScores;
        } else {
            calculateWalkingScore(weather, activityScores);
        }
        return activityScores;
    }

    private void calculateWalkingScore(DailyWeatherDTO weather, ActivityScores activityScores) {
        ScoreObject temperatureScore = findScoreObject(weather.temperatureApparentAvg(), ratingSystem.getWalking().getTemperature());
        activityScores.getWalkingScoreReason().put("Average Temperature Apparent", temperatureScore.getNote());

        ScoreObject preciScore = findScoreObject(weather.precipitationProbabilityMax(), ratingSystem.getWalking().getPrecipitation());
        activityScores.getWalkingScoreReason().put("Average Precipitation Probability", preciScore.getNote());

        ScoreObject windSpeedScore = findScoreObject(weather.windSpeedMax(), ratingSystem.getWalking().getWind());
        activityScores.getWalkingScoreReason().put("Average Temperature Apparent", windSpeedScore.getNote());

        Map<String, Float> weight = ratingSystem.getWalking().getWeightMap();
        Integer walkingScore = (int) (temperatureScore.getScore() * weight.get("temperature") + preciScore.getScore() * weight.get("precipitation") + windSpeedScore.getScore() * weight.get("wind"));
        activityScores.setWalkingScore(walkingScore);
        System.out.println("new walking score: " + walkingScore);
    }
//
//    private void calculateCyclingScore(DailyWeatherDTO weather, ActivityScores activityScores) {
//        System.out.println("weather.temperatureApparentAvg(): " + weather.temperatureApparentAvg());
//        System.out.println("weather.precipitationProbabilityAvg(): " + weather.precipitationProbabilityMax());
//        System.out.println("weather.windSpeedAvg(): " + weather.windSpeedMax());
//        ScoreObject temperatureScore = findScoreObject(weather.temperatureApparentAvg(), ratingSystem.getCycling().getTemperature());
//        activityScores.getCyclingScoreReason().put("Average Temperature Apparent", temperatureScore.getNote());
//
//        ScoreObject preciScore = findScoreObject(weather.precipitationProbabilityAvg(), ratingSystem.getCycling().getPrecipitation());
//        activityScores.getCyclingScoreReason().put("Average Precipitation Probability", preciScore.getNote());
//
//        ScoreObject windSpeedScore = findScoreObject(weather.windSpeedAvg(), ratingSystem.getCycling().getWindSpeed());
//        activityScores.getCyclingScoreReason().put("Average Temperature Apparent", windSpeedScore.getNote());
//
//        Map<String, Float> weight = ratingSystem.getCycling().getWeightMap();
//        Integer walkingScore = (int) (temperatureScore.getScore() * weight.get("temperature") + preciScore.getScore() * weight.get("precipitation") + windSpeedScore.getScore() * weight.get("windSpeed"));
//        activityScores.setCyclingScore(walkingScore);
//        System.out.println("new walking score: " + walkingScore);
//    }

    private ScoreObject findScoreObject(double value, List<ScoreObject> scoreObjects) {
        Optional<ScoreObject> result = scoreObjects.stream().filter(scoreObject -> value >= scoreObject.getMin() && value < scoreObject.getMax()).findFirst();
        if (result.isEmpty()) {
            System.out.println("ERROR: no corresponding score");
            return new ScoreObject();
        } else {
            return result.get();
        }
    }


}
