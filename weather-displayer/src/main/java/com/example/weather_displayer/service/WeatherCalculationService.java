package com.example.weather_displayer.service;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.weather_displayer.model.*;
import com.example.weather_displayer.model.calculateHelper.*;
import com.example.weather_displayer.model.displayHelper.CurrentSelection;
import com.example.weather_displayer.model.displayHelper.WeatherFieldCalculationInfo;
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
        System.out.println("ratingSystem.getActivities().size(): " + ratingSystem.getActivities().get(Activity.WALKING).getTemperature());
        System.out.println("rating system walking temperature size: " + ratingSystem.getActivities().get(Activity.WALKING).getTemperature().size());
        getAllDailyWeatherFromStorerAndCalculate();
        currentSelection = new CurrentSelection(citiesFiveDayScores.keySet().stream().findFirst().orElse(null), Activity.WALKING, 0, LocalDateTime.now().getHour());
        calculateCurrentSelectionHourlyWeatherScores();
    }

    public Set<WeatherField> getCurrentActivityWeatherFields() {
        return ratingSystem.getActivities().get(currentSelection.getActivity()).getWeightMap().keySet();
    }

    public WeatherFieldCalculationInfo getWeatherFieldCalculationInfo(WeatherField weatherField) {
        return new WeatherFieldCalculationInfo(calculateMarkerPosition(weatherField), calculateWeight(weatherField), calculateIdealDescription(weatherField));
    }

    public int calculateWeight(WeatherField weatherField) {
        return (int) (ratingSystem.getActivities().get(currentSelection.getActivity()).getWeightMap().get(weatherField) * 100);
    }

    public String calculateIdealDescription(WeatherField weatherField) {
        List<Range> ranges = ratingSystem.getActivities().get(currentSelection.getActivity()).getZones().get(weatherField);
        return switch (weatherField) {
            case TEMPERATURE -> {
                Range middle = ranges.get(2);
                yield "Ideal " + middle.min() + "-" + middle.max() + "°C";
            }
            case PRECIPITATION -> "Ideal under " + ranges.getFirst().max() + " %";
            case WIND -> "Ideal under " + ranges.getFirst().max() + " km/h";
            case UVINDEX -> "Ideal under " + ranges.getFirst().max();
        };
    }

    public double calculateMarkerPosition(WeatherField weatherField) {
        double weatherFieldValue = getCurrentHourScore().calculationBasis().weatherFieldValueMap().get(weatherField);
        System.out.println("weather field: " + weatherField);
        System.out.println("ratingSystem.getActivities().get(currentSelection.getActivity()).getZones(): " + ratingSystem.getActivities().get(currentSelection.getActivity()).getZones().get(weatherField).size());
        List<Range> ranges = ratingSystem.getActivities().get(currentSelection.getActivity()).getZones().get(weatherField);
        return calculateMarkerPosition(weatherFieldValue, ranges);
    }

    public CurrentHourScore getCurrentHourScore() {
        return Objects.requireNonNull(getCurrentHourScores().stream()
                .filter(currentHourScore -> currentHourScore.hour() == getCurrentSelection().getCurrentHour())
                .findFirst().orElse(null));
    }

    private double calculateMarkerPosition(double value, List<Range> ranges) {
        if (value < ranges.getFirst().min()) return 0;
        if (value >= ranges.getLast().min()) return 100;
        for (var i = 0; i < ranges.size(); i++) {
            Range range = ranges.get(i);
            if (range.contains(value)) {
                double percentageWithinRange = (value - range.min()) / (range.max() - range.min());
                double lengthOfEachRange = (double) 100 / ranges.size();
                return lengthOfEachRange * (i + percentageWithinRange);
            }
        }
        System.out.println("cannot find any range");
        return 0;
    }

    public void calculateCurrentSelectionHourlyWeatherScores() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("city", currentSelection.getCity());
        headers.set("date", getCurrentLocalDate().toString());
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
            calculateFiveDayScoreForOneCity(city, allCityDailyWeatherMap);
        }
    }

    private void calculateFiveDayScoreForOneCity(String city, Map<String, List<DailyWeatherDTO>> allCityDailyWeatherMap) {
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
        List<WeatherFieldDisplayObject> subScore = new ArrayList<>();
        List<String> reasons = new ArrayList<>();
        ActivityRatingCriteria ratingCriteria = ratingSystem.getActivities().get(activity);

        System.out.println("getting temperatureScore for activity: " + activity);
        ScoreObject temperatureScore = findScoreObject(calculationBasis.weatherFieldValueMap().get(WeatherField.TEMPERATURE), ratingCriteria.getTemperature());
        reasons.add(temperatureScore.getNote());
        WeatherFieldDisplayObject temp = new WeatherFieldDisplayObject(WeatherField.TEMPERATURE, "Feels-like temperature", temperatureScore.getScore());
        subScore.add(temp);

        System.out.println("getting preciScore for activity: " + activity);
        ScoreObject preciScore = findScoreObject(calculationBasis.weatherFieldValueMap().get(WeatherField.PRECIPITATION), ratingCriteria.getPrecipitation());
        reasons.add(preciScore.getNote());
        WeatherFieldDisplayObject preci = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? new WeatherFieldDisplayObject(WeatherField.PRECIPITATION, "Precipitation chance", preciScore.getScore())
                : new WeatherFieldDisplayObject(WeatherField.PRECIPITATION, "Rain intensity", preciScore.getScore());
        subScore.add(preci);

        System.out.println("getting windScore for activity: " + activity);
        ScoreObject windScore = findScoreObject(calculationBasis.weatherFieldValueMap().get(WeatherField.WIND), ratingCriteria.getWind());
        reasons.add(windScore.getNote());
        WeatherFieldDisplayObject wind = activity.equals(Activity.MOTORCYCLING)
                ? new WeatherFieldDisplayObject(WeatherField.WIND,"Wind gust", windScore.getScore())
                : new WeatherFieldDisplayObject(WeatherField.WIND, "Wind speed", windScore.getScore());
        subScore.add(wind);

        finalScore = calculateFinalScore(temperatureScore, preciScore, windScore, ratingCriteria.getWeightMap());

        if (activity.equals(Activity.PICNIC)) {
            System.out.println("getting uvIndexScore for activity: " + activity);
            System.out.println("ratingCriteria.getUvIndex().size(): " + ratingCriteria.getUvIndex().size());
            ScoreObject uvIndexScore = findScoreObject(calculationBasis.weatherFieldValueMap().get(WeatherField.UVINDEX), ratingCriteria.getUvIndex());
            reasons.add(uvIndexScore.getNote());
            WeatherFieldDisplayObject uv = new WeatherFieldDisplayObject(WeatherField.UVINDEX, "UV index", uvIndexScore.getScore());
            subScore.add(uv);

            finalScore += (int) (uvIndexScore.getScore() * ratingCriteria.getWeightMap().get(WeatherField.UVINDEX));
        }
        if (finalScore > 100) finalScore = 100;
//        System.out.println("activity: " + activity + " finalScore: " + finalScore);
        return new ActivityScoreObject(finalScore, subScore, reasons);
    }

    private CalculationBasis getCalculationBasisForDaily(Activity activity, DailyWeatherDTO weather) {
        Map<WeatherField, Double> weatherFieldDoubleMap = new HashMap<>();
        double tempValue = weather.temperatureApparentAvg();
        weatherFieldDoubleMap.put(WeatherField.TEMPERATURE, tempValue);
        double preciValue = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? weather.precipitationProbabilityMax()
                : weather.rainIntensityMax();
        weatherFieldDoubleMap.put(WeatherField.PRECIPITATION, preciValue);
        double windValue = activity.equals(Activity.MOTORCYCLING)
                ? weather.windGustMax()
                : weather.windSpeedMax();
        weatherFieldDoubleMap.put(WeatherField.WIND, windValue);
        double uvValue = weather.uvIndexMax();
        weatherFieldDoubleMap.put(WeatherField.UVINDEX, uvValue);
        return new CalculationBasis(weather.weatherCodeMax(), weatherFieldDoubleMap);
    }

    private CalculationBasis getCalculationBasisForHourly(Activity activity, HourlyWeatherDTO weather) {
        Map<WeatherField, Double> weatherFieldDoubleMap = new HashMap<>();
        double tempValue = weather.temperatureApparent();
        weatherFieldDoubleMap.put(WeatherField.TEMPERATURE, tempValue);
        double preciValue = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? weather.precipitationProbability()
                : weather.rainIntensity();
        weatherFieldDoubleMap.put(WeatherField.PRECIPITATION, preciValue);
        double windValue = activity.equals(Activity.MOTORCYCLING)
                ? weather.windGust()
                : weather.windSpeed();
        weatherFieldDoubleMap.put(WeatherField.WIND, windValue);
        double uvValue = weather.uvIndex();
        weatherFieldDoubleMap.put(WeatherField.UVINDEX, uvValue);
        return new CalculationBasis(weather.weatherCode(), weatherFieldDoubleMap);
    }

    private int calculateFinalScore(ScoreObject temp, ScoreObject preci, ScoreObject wind, Map<WeatherField, Float> weight) {
        return (int) (temp.getScore() * weight.get(WeatherField.TEMPERATURE) + preci.getScore() * weight.get(WeatherField.PRECIPITATION) + wind.getScore() * weight.get(WeatherField.WIND));
    }

    private ScoreObject findScoreObject(double value, List<ScoreObject> scoreObjects) {
        System.out.println("value: "  + value);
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

    public RatingSystem getRatingSystem() {
        return ratingSystem;
    }
}
