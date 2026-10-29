package com.example.weather_displayer.service;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.weather_displayer.model.*;
import com.example.weather_displayer.model.calculateHelper.*;
import com.example.weather_displayer.model.displayHelper.CurrentSelection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class WeatherCalculationService {
    CurrentSelection currentSelection;
    RatingSystem ratingSystem;
    Map<String, CityFiveDayScore> citiesFiveDayScores = new LinkedHashMap<>();
    List<CurrentHourScore> hourlyWeatherScores = new ArrayList<>();

    String BAD_WEATHER_REASON = "Severe weather conditions such as heavy rain, snow, ice pellets, or thunderstorms are forecasted, creating hazardous environments and absolute loss of traction for all outdoor activities.";
    String RAINY_WEATHER_REASON = "Reduced visibility from fog or active precipitation has developed, restricting high-speed vehicles and open-air setups while remaining manageable only for slow-paced walking.";

    public WeatherCalculationService(ResourceLoader resourceLoader) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        ratingSystem = objectMapper.readValue(resourceLoader.getResource("classpath:weather-rating-system.json").getFile(), RatingSystem.class);
        getAllDailyWeatherFromStorerAndCalculate();
        currentSelection = new CurrentSelection(citiesFiveDayScores.keySet().stream().findFirst().orElse(null), Activity.WALKING, 0, LocalDateTime.now().getHour());
        calculateCurrentSelectionHourlyWeatherScores();
    }

    public void calculateCurrentSelectionHourlyWeatherScores() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("city", currentSelection.getCity());
        headers.set("date", getCurrentLocalDate().toString());
        System.out.println("city: " + currentSelection.getCity());
        System.out.println("date: " + getCurrentLocalDate().toString());
        ResponseEntity<List<HourlyWeatherDTO>> response;
        response = restTemplate.exchange("http://localhost:8081/getHourlyWeatherByCityAndDate", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {
        });
        assert response.getBody() != null;
        if (response.getBody().isEmpty()) {
            citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().removeFirst();
            headers.remove("date");
            headers.set("date", getCurrentLocalDate().toString());
            System.out.println("new date: " + getCurrentLocalDate().toString());
            response = restTemplate.exchange("http://localhost:8081/getHourlyWeatherByCityAndDate", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {
            });
        }
        List<HourlyWeatherDTO> hourlyWeatherDTOS = response.getBody();
        assert hourlyWeatherDTOS != null;
        System.out.println("hourlyWeatherDTOS: " + hourlyWeatherDTOS.size());

        for (var hourlyWeather : hourlyWeatherDTOS) {
            CalculationBasis calculationBasis = getCalculationBasisForHourly(currentSelection.getActivity(), hourlyWeather);
            ActivityScoreObject activityScoreObject = checkWeatherCodeAndCalculateActivityScore(currentSelection.getActivity(), calculationBasis);
            int score = activityScoreObject.getScore();
            CurrentHourScore hourlyWeatherScore = new CurrentHourScore(hourlyWeather.hour(),
                    score,
                    getScoreEvaluation(score),
                    activityScoreObject.getReasons().getFirst(),
                    calculationBasis,
                    activityScoreObject.getSubScore(),
                    ratingSystem.getWeatherCode().get(hourlyWeather.weatherCode()));
            hourlyWeatherScores.add(hourlyWeatherScore);
            System.out.println("new hour score: " + score);
        }
    }

    public LocalDate getCurrentLocalDate() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getDate();
    }

    public void getAllDailyWeatherFromStorerAndCalculate(){
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<Map<String, List<DailyWeatherDTO>>> response = restTemplate.exchange("http://localhost:8081/getAllCityDailyWeather", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        Map<String, List<DailyWeatherDTO>> allCityDailyWeatherMap = response.getBody();
        assert allCityDailyWeatherMap != null;
        for (var city : allCityDailyWeatherMap.keySet()) {
            calculateCityFiveDayScoreForOneCity(city, allCityDailyWeatherMap);
        }
    }

    private void calculateCityFiveDayScoreForOneCity(String city, Map<String, List<DailyWeatherDTO>> allCityDailyWeatherMap) {
        List<DailyActivitiesScore> dailyActivitiesScoreList = new ArrayList<>();
        List<DailyWeatherDTO> cityFiveDayWeather = allCityDailyWeatherMap.get(city);
        for (var dailyWeather : cityFiveDayWeather) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(dailyWeather.time().substring(0, 10), formatter);
            Map<Activity, ActivityScoreObject> dailyScore = calculateAllActivityScores(dailyWeather);
            dailyActivitiesScoreList.add(new DailyActivitiesScore(date, dailyScore));
        }
        CityFiveDayScore cityFiveDayScore = new CityFiveDayScore(city, cityFiveDayWeather.getFirst().name(), dailyActivitiesScoreList);
        citiesFiveDayScores.put(city, cityFiveDayScore);
    }

    private Map<Activity, ActivityScoreObject> calculateAllActivityScores(DailyWeatherDTO weather) {
        Map<Activity, ActivityScoreObject> result = new LinkedHashMap<>();
        for (var activity: Activity.values()) {
            CalculationBasis calculationBasis = getCalculationBasisForDaily(activity, weather);
            result.put(activity, checkWeatherCodeAndCalculateActivityScore(activity, calculationBasis));
        }

        return result;
    }

    private ActivityScoreObject checkWeatherCodeAndCalculateActivityScore(Activity activity, CalculationBasis calculationBasis) {
        ActivityScoreObject score;
        if (calculationBasis.weatherCode() > 4200) {
            // Anything more than light rain
            score = new ActivityScoreObject(0, new ArrayList<>(), List.of(BAD_WEATHER_REASON));

        } else if (calculationBasis.weatherCode() > 2100) {
            // Anything more than light fog
            score = activity.equals(Activity.WALKING)
                    ? calculateActivityScore(activity, calculationBasis)
                    : new ActivityScoreObject(0, new ArrayList<>(), List.of(RAINY_WEATHER_REASON));
        } else {
            score = calculateActivityScore(activity, calculationBasis);
        }
        return score;
    }

    private ActivityScoreObject calculateActivityScore(Activity activity, CalculationBasis calculationBasis) {
        int finalScore;
        List<WeatherNameValueObject> subScore = new ArrayList<>();
        List<String> reasons = new ArrayList<>();
        ActivityRatingCriteria ratingCriteria = ratingSystem.getActivities().get(activity);

        ScoreObject temperatureScore = findScoreObject(calculationBasis.temp(), ratingCriteria.getTemperature());
        reasons.add(temperatureScore.getNote());
        WeatherNameValueObject temp = new WeatherNameValueObject("Feels-like temperature", temperatureScore.getScore());
        subScore.add(temp);

        ScoreObject preciScore = findScoreObject(calculationBasis.preci(), ratingCriteria.getPrecipitation());
        reasons.add(preciScore.getNote());
        WeatherNameValueObject preci = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? new WeatherNameValueObject("Precipitation chance", preciScore.getScore())
                : new WeatherNameValueObject("Rain intensity", preciScore.getScore());
        subScore.add(preci);

        ScoreObject windScore = findScoreObject(calculationBasis.wind(), ratingCriteria.getWind());
        reasons.add(windScore.getNote());
        WeatherNameValueObject wind = activity.equals(Activity.MOTORCYCLING)
                ? new WeatherNameValueObject("Wind gust", windScore.getScore())
                : new WeatherNameValueObject("Wind speed", windScore.getScore());
        subScore.add(wind);

        finalScore = calculateFinalScore(temperatureScore, preciScore, windScore, ratingCriteria.getWeightMap());

        if (activity.equals(Activity.PICNIC)) {
            ScoreObject uvIndexScore = findScoreObject(calculationBasis.uv(), ratingCriteria.getUvIndex());
            reasons.add(uvIndexScore.getNote());
            WeatherNameValueObject uv = new WeatherNameValueObject("UV index", uvIndexScore.getScore());
            subScore.add(uv);

            finalScore += (int) (uvIndexScore.getScore() * ratingCriteria.getWeightMap().get("uvIndex"));
        }
        if (finalScore > 100) finalScore = 100;
//        System.out.println("activity: " + activity + " finalScore: " + finalScore);
        return new ActivityScoreObject(finalScore, subScore, reasons);
    }

    private CalculationBasis getCalculationBasisForDaily(Activity activity, DailyWeatherDTO weather) {
        double tempValue = weather.temperatureApparentAvg();
        double preciValue = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? weather.precipitationProbabilityMax()
                : weather.rainIntensityMax();
        double windValue = activity.equals(Activity.MOTORCYCLING)
                ? weather.windGustMax()
                : weather.windSpeedMax();
        int uvValue = weather.uvIndexMax();
        return new CalculationBasis(weather.weatherCodeMax(), tempValue, preciValue, windValue, uvValue);
    }

    private CalculationBasis getCalculationBasisForHourly(Activity activity, HourlyWeatherDTO weather) {
        double tempValue = weather.temperatureApparent();
        double preciValue = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? weather.precipitationProbability()
                : weather.rainIntensity();
        double windValue = activity.equals(Activity.MOTORCYCLING)
                ? weather.windGust()
                : weather.windSpeed();
        int uvValue = weather.uvIndex();
        return new CalculationBasis(weather.weatherCode(), tempValue, preciValue, windValue, uvValue);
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

    public String getScoreEvaluation(int score) {
        if (score >= 70) {
            return "good";
        } else if (score >= 45) {
            return "fair";
        } else {
            return "poor";
        }
    }

    public Map<String, CityFiveDayScore> getCitiesFiveDayScores() {
        return citiesFiveDayScores;
    }

    public CurrentSelection getCurrentSelection() {
        return currentSelection;
    }

    public List<CurrentHourScore> getCurrentHourScores() {
        return hourlyWeatherScores;
    }
}
