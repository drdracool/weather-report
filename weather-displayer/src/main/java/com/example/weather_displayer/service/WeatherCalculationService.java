package com.example.weather_displayer.service;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.weather_displayer.model.*;
import com.example.weather_displayer.model.calculateHelper.*;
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
    Map<String, CityFiveDayScore> citiesFiveDayScores = new LinkedHashMap<>();

    String BAD_WEATHER_REASON = "Severe weather conditions such as heavy rain, snow, ice pellets, or thunderstorms are forecasted, creating hazardous environments and absolute loss of traction for all outdoor activities.";
    String RAINY_WEATHER_REASON = "Reduced visibility from fog or active precipitation has developed, restricting high-speed vehicles and open-air setups while remaining manageable only for slow-paced walking.";

    public WeatherCalculationService(ResourceLoader resourceLoader) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        ratingSystem = objectMapper.readValue(resourceLoader.getResource("classpath:weather-rating-system.json").getFile(), RatingSystem.class);
        getAllCityDailyWeatherFromStorerAndCalculate();
    }

    public void getAllCityDailyWeatherFromStorerAndCalculate(){
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<Map<String, List<DailyWeatherDTO>>> response = restTemplate.exchange("http://localhost:8081/getAllCityDailyWeather", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        Map<String, List<DailyWeatherDTO>> allCityDailyWeatherMap = response.getBody();
        assert allCityDailyWeatherMap != null;
        for (var city : allCityDailyWeatherMap.keySet()) {
            List<DailyActivitiesScore> dailyActivitiesScoreList = new ArrayList<>();
//            System.out.println("start calculating city: " + city);
            List<DailyWeatherDTO> cityFiveDayWeather = allCityDailyWeatherMap.get(city);
            for (var dailyWeather : cityFiveDayWeather) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate date = LocalDate.parse(dailyWeather.time().substring(0, 10), formatter);
//                System.out.println("date: " + date);
                Map<Activity, ActivityScoreObject> dailyScore = calculateAllActivityScores(dailyWeather);
                dailyActivitiesScoreList.add(new DailyActivitiesScore(date, dailyScore));
            }
            CityFiveDayScore cityFiveDayScore = new CityFiveDayScore(city, cityFiveDayWeather.getFirst().name(), dailyActivitiesScoreList);
            citiesFiveDayScores.put(city, cityFiveDayScore);
        }
    }

    private Map<Activity, ActivityScoreObject> calculateAllActivityScores(DailyWeatherDTO weather) {
        Map<Activity, ActivityScoreObject> result = new LinkedHashMap<>();
        for (var activity: Activity.values()) {
            if (weather.weatherCodeMax() > 4200) {
                // Anything more than light rain
                ActivityScoreObject score = new ActivityScoreObject(0, List.of(BAD_WEATHER_REASON));
                result.put(activity, score);
            } else if (weather.weatherCodeMax() > 2100) {
                // Anything more than light fog
                ActivityScoreObject score = activity.equals(Activity.WALKING)
                                            ? calculateActivityScore(activity, weather)
                                            : new ActivityScoreObject(0, List.of(RAINY_WEATHER_REASON));
                result.put(activity, score);
            } else {
                ActivityScoreObject score = calculateActivityScore(activity, weather);
                result.put(activity, score);
            }
        }

        return result;
    }

    private ActivityScoreObject calculateActivityScore(Activity activity, DailyWeatherDTO weather) {
        int finalScore;
        List<String> reasons = new ArrayList<>();
        ActivityRatingCriteria ratingCriteria = ratingSystem.getActivities().get(activity);
        ScoreObject temperatureScore = findScoreObject(weather.temperatureApparentAvg(), ratingCriteria.getTemperature());
        reasons.add(temperatureScore.getNote());

        double preciValue = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? weather.precipitationProbabilityMax()
                : weather.rainIntensityMax();

        double windValue = activity.equals(Activity.MOTORCYCLING)
                            ? weather.windGustMax()
                            : weather.windSpeedMax();

        ScoreObject preciScore = findScoreObject(preciValue, ratingCriteria.getPrecipitation());
        reasons.add(preciScore.getNote());

        ScoreObject windScore = findScoreObject(windValue, ratingCriteria.getWind());
        reasons.add(windScore.getNote());

        finalScore = calculateFinalScore(temperatureScore, preciScore, windScore, ratingCriteria.getWeightMap());

        if (activity.equals(Activity.PICNIC)) {
            ScoreObject uvIndexScore = findScoreObject(weather.uvIndexMax(), ratingCriteria.getUvIndex());
            reasons.add(uvIndexScore.getNote());
            finalScore += (int) (uvIndexScore.getScore() * ratingCriteria.getWeightMap().get("uvIndex"));
        }
        if (finalScore > 100) finalScore = 100;
//        System.out.println("activity: " + activity + " finalScore: " + finalScore);
        return new ActivityScoreObject(finalScore, reasons);
    }

    private int calculateFinalScore(ScoreObject temp, ScoreObject preci, ScoreObject wind, Map<String, Float> weight) {
        return (int) (temp.getScore() * weight.get("temperature") + preci.getScore() * weight.get("precipitation") + wind.getScore() * weight.get("wind"));
    }

    private ScoreObject findScoreObject(double value, List<ScoreObject> scoreObjects) {
        Optional<ScoreObject> result = scoreObjects.stream().filter(scoreObject -> value >= scoreObject.getMin() && value < scoreObject.getMax()).findFirst();
        if (result.isEmpty()) {
            System.out.println("ERROR: no corresponding score");
            return new ScoreObject();
        } else {
            return result.get();
        }
    }

    public Map<String, CityFiveDayScore> getCitiesFiveDayScores() {
        return citiesFiveDayScores;
    }
}
