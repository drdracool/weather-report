package com.example.weather_displayer.service;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.weather_displayer.model.*;
import com.example.weather_displayer.model.calculateHelper.*;
import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import com.example.weather_displayer.model.displayHelper.WeatherSubScoreInfo;
import com.example.weather_displayer.model.displayHelper.WeatherSubScoreValue;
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
    Map<String, CityAllDaysScores> allCityAllDayScores = new LinkedHashMap<>();
    List<CurrentHourScore> hourlyScores;
    CurrentHourScore hourlyScore;

    String BAD_WEATHER_REASON = "Severe weather conditions such as heavy rain, snow, ice pellets, or thunderstorms are forecasted, creating hazardous environments and absolute loss of traction for all outdoor activities.";
    String RAINY_WEATHER_REASON = "Reduced visibility from fog or active precipitation has developed, restricting high-speed vehicles and open-air setups while remaining manageable only for slow-paced walking.";

    public WeatherCalculationService(ResourceLoader resourceLoader) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        ratingSystem = objectMapper.readValue(resourceLoader.getResource("classpath:weather-rating-system.json").getFile(), RatingSystem.class);
        getAllDailyWeatherFromStorerAndCalculate();
        currentSelection = new CurrentSelection(allCityAllDayScores.keySet().stream().findFirst().orElse(null), Activity.WALKING, 0, LocalDateTime.now().getHour());
        recalculateHourlyScores();
    }

    public void recalculateHourlyScores() {
        System.out.println("recalculateHourlyScores");
        hourlyScores = calculateHourlyWeatherScores();
        hourlyScore = calculateCurrentHourScore();
    }

    public Set<WeatherField> getCurrentActivityWeatherFields() {
        return ratingSystem.getActivities().get(currentSelection.getActivity()).getWeightMap().keySet();
    }

    public WeatherSubScoreInfo getWeatherSubScoreInfo(WeatherField weatherField) {
        return new WeatherSubScoreInfo(calculateMarkerPosition(weatherField), calculateWeight(weatherField), calculateIdealDescription(weatherField));
    }

    public int calculateWeight(WeatherField weatherField) {
        return (int) (ratingSystem.getActivities().get(currentSelection.getActivity()).getWeightMap().get(weatherField) * 100);
    }

    public String calculateIdealDescription(WeatherField weatherField) {
        List<Range> ranges = ratingSystem.getActivities().get(currentSelection.getActivity()).getZones().get(weatherField);
        String preciUnit = (currentSelection.getActivity().equals(Activity.WALKING) || currentSelection.getActivity().equals(Activity.PICNIC))
                ? " %"
                : " mm/hr";
        return switch (weatherField) {
            case TEMPERATURE -> {
                Range middle = ranges.get(2);
                yield "Ideal " + middle.min() + "-" + middle.max() + "°C";
            }
            case PRECIPITATION -> "Ideal under " + ranges.getFirst().max() + preciUnit;
            case WIND -> "Ideal under " + ranges.getFirst().max() + " m/s";
            case UVINDEX -> "Ideal under " + ranges.getFirst().max();
        };
    }

    public double calculateMarkerPosition(WeatherField weatherField) {
        double weatherFieldValue = hourlyScore.subScores().get(weatherField).value();
        List<Range> ranges = ratingSystem.getActivities().get(currentSelection.getActivity()).getZones().get(weatherField);

        return calculateMarkerPosition(weatherFieldValue, ranges);
    }

    public CurrentHourScore calculateCurrentHourScore() {
        Optional<CurrentHourScore> currentHourScore = hourlyScores.stream()
                .filter(s -> s.hour() == getCurrentSelection().getCurrentHour())
                .findFirst();
        if (currentHourScore.isPresent()) {
            return currentHourScore.get();
        } else {
            currentSelection.setCurrentHour(hourlyScores.getFirst().hour());
            return hourlyScores.getFirst();
        }
    }

    private double calculateMarkerPosition(double value, List<Range> ranges) {
        if (value < ranges.getFirst().min()) return 0;
        if (value >= ranges.getLast().max()) return 100;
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

    public List<CurrentHourScore> calculateHourlyWeatherScores() {
        List<CurrentHourScore> hourlyWeatherScores = new ArrayList<>();

        List<HourlyWeatherDTO> hourlyWeatherDTOS = getHourlyWeatherData();
        System.out.println("hourlyWeatherDTOS: " + hourlyWeatherDTOS);
        assert hourlyWeatherDTOS != null;


        for (var hourlyWeather : hourlyWeatherDTOS) {
            hourlyWeatherScores.add(calculateHourlyWeatherScore(hourlyWeather));
        }
        return hourlyWeatherScores;
    }

    private List<HourlyWeatherDTO> getHourlyWeatherData() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("city", currentSelection.getCity());
        headers.set("date", getCurrentLocalDate().toString());
        ResponseEntity<List<HourlyWeatherDTO>> response;
        System.out.println("city: " + currentSelection.getCity());
        System.out.println("first try date: " + getCurrentLocalDate().toString());
        response = restTemplate.exchange("http://localhost:8081/getHourlyWeatherByCityAndDate", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {
        });
        assert response.getBody() != null;
        if (response.getBody().isEmpty()) {
            allCityAllDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().removeFirst();
            headers.remove("date");
            headers.set("date", getCurrentLocalDate().toString());
            System.out.println("second try date: " + getCurrentLocalDate().toString());
            System.out.println("new date: " + getCurrentLocalDate().toString());
            response = restTemplate.exchange("http://localhost:8081/getHourlyWeatherByCityAndDate", HttpMethod.GET, new HttpEntity<>(headers), new ParameterizedTypeReference<>() {
            });
        }
        return response.getBody();
    }

    private CurrentHourScore calculateHourlyWeatherScore(HourlyWeatherDTO hourlyWeather) {
        CalculationBasis calculationBasis = getCalculationBasisForHourly(currentSelection.getActivity(), hourlyWeather);
        System.out.println("hourlyWeather.hour(): " + hourlyWeather.hour());
        System.out.println("preci value: " + calculationBasis.weatherFieldValueMap().get(WeatherField.PRECIPITATION));
        ActivityScoreObject activityScoreObject = calculateActivityScore(currentSelection.getActivity(), calculationBasis);

        int score = activityScoreObject.score();
        return new CurrentHourScore(hourlyWeather.hour(),
                score,
                getScoreEvaluation(score),
                activityScoreObject.reasons().getFirst(),
                activityScoreObject.subScore(),
                ratingSystem.getWeatherCode().get(hourlyWeather.weatherCode()));
    }

    public LocalDate getCurrentLocalDate() {
        return allCityAllDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getDate();
    }

    public void getAllDailyWeatherFromStorerAndCalculate(){
        Map<String, List<DailyWeatherDTO>> allCityDailyWeatherMap = getDailyWeatherData();
        assert allCityDailyWeatherMap != null;
        for (var cityDailyWeather : allCityDailyWeatherMap.entrySet()) {
            calculateAllDaysScoreForOneCity(cityDailyWeather.getKey(), cityDailyWeather.getValue());
        }
        System.out.println("vienna daily weather size: " + allCityAllDayScores.get("vienna").getDailyActivitiesScores().size());
    }

    private Map<String, List<DailyWeatherDTO>> getDailyWeatherData() {
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<Map<String, List<DailyWeatherDTO>>> response = restTemplate.exchange("http://localhost:8081/getAllCityDailyWeather", HttpMethod.GET, null, new ParameterizedTypeReference<>() {
        });
        return response.getBody();
    }

    private void calculateAllDaysScoreForOneCity(String city, List<DailyWeatherDTO> cityAllDaysWeather) {
        List<DailyActivitiesScore> dailyActivitiesScoreList = new ArrayList<>();
        System.out.println("city name: " + city);
        System.out.println("cityAllDaysWeather: " + cityAllDaysWeather.size());
        for (var dailyWeather : cityAllDaysWeather) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(dailyWeather.time().substring(0, 10), formatter);
            Map<Activity, ActivityScoreObject> dailyScore = calculateAllActivityScores(dailyWeather);
            dailyActivitiesScoreList.add(new DailyActivitiesScore(date, dailyScore));
        }
        CityAllDaysScores onecityAllDaysScores = new CityAllDaysScores(city, cityAllDaysWeather.getFirst().name(), dailyActivitiesScoreList);
        allCityAllDayScores.put(city, onecityAllDaysScores);
    }

    private Map<Activity, ActivityScoreObject> calculateAllActivityScores(DailyWeatherDTO weather) {
        Map<Activity, ActivityScoreObject> result = new LinkedHashMap<>();
        for (var activity: Activity.values()) {
            CalculationBasis calculationBasis = getCalculationBasisForDaily(activity, weather);
            result.put(activity, calculateActivityScore(activity, calculationBasis));
        }

        return result;
    }

    private ActivityScoreObject calculateActivityScore(Activity activity, CalculationBasis calculationBasis) {
        int finalScore = 0;
        Map<WeatherField, WeatherSubScoreValue> subScore = new LinkedHashMap<>();
        List<String> reasons = new ArrayList<>();
        ActivityRatingCriteria ratingCriteria = ratingSystem.getActivities().get(activity);

        double tempValue = calculationBasis.weatherFieldValueMap().get(WeatherField.TEMPERATURE);
        ScoreObject temperatureScore = findScoreObject(tempValue, ratingCriteria.getTemperature());
        reasons.add(temperatureScore.getNote());
        WeatherSubScoreValue temp = new WeatherSubScoreValue("Feels-like temperature", tempValue, "°C", temperatureScore.getScore());
        subScore.put(WeatherField.TEMPERATURE, temp);

        double preciValue = calculationBasis.weatherFieldValueMap().get(WeatherField.PRECIPITATION);
        ScoreObject preciScore = findScoreObject(preciValue, ratingCriteria.getPrecipitation());
        reasons.add(preciScore.getNote());
        WeatherSubScoreValue preci = (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC))
                ? new WeatherSubScoreValue("Precipitation chance", preciValue, "%", preciScore.getScore())
                : new WeatherSubScoreValue("Rain intensity", preciValue, "mm/hr", preciScore.getScore());
        subScore.put(WeatherField.PRECIPITATION, preci);

        double windValue = calculationBasis.weatherFieldValueMap().get(WeatherField.WIND);
        ScoreObject windScore = findScoreObject(windValue, ratingCriteria.getWind());
        reasons.add(windScore.getNote());
        WeatherSubScoreValue wind = activity.equals(Activity.MOTORCYCLING)
                ? new WeatherSubScoreValue("Wind gust", windValue, "m/s", windScore.getScore())
                : new WeatherSubScoreValue("Wind speed", windValue, "m/s", windScore.getScore());
        subScore.put(WeatherField.WIND, wind);

        if (activity.equals(Activity.PICNIC)) {
            double uvIndexValue = calculationBasis.weatherFieldValueMap().get(WeatherField.UVINDEX);
            ScoreObject uvIndexScore = findScoreObject(uvIndexValue, ratingCriteria.getUvIndex());
            reasons.add(uvIndexScore.getNote());
            WeatherSubScoreValue uv = new WeatherSubScoreValue("UV index", uvIndexValue, "", uvIndexScore.getScore());
            subScore.put(WeatherField.UVINDEX, uv);

            finalScore += (int) (uvIndexScore.getScore() * ratingCriteria.getWeightMap().get(WeatherField.UVINDEX));
        }

        if (calculationBasis.weatherCode() > 4200) {
            // Anything more than light rain
            finalScore = 0;
            reasons = List.of(BAD_WEATHER_REASON);
        } else if (calculationBasis.weatherCode() > 2100) {
            // Anything more than light fog
            if (!activity.equals(Activity.WALKING)) {
                finalScore = 0;
                reasons = List.of(RAINY_WEATHER_REASON);
            }
        } else {
            finalScore = calculateFinalScore(temperatureScore, preciScore, windScore, ratingCriteria.getWeightMap());
            if (finalScore > 100) finalScore = 100;
        }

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
        System.out.println("city: " + weather.city());
        System.out.println("activity: " + activity);
        System.out.println("weather.precipitationProbability(): " + weather.precipitationProbability());
        System.out.println("weather.rainIntensity(): " + weather.rainIntensity());
        System.out.println("preciValue: " + preciValue);
        System.out.println("weather.city().equals(\"tokyo\"): " + weather.city().equals("tokyo"));
        System.out.println("activity.equals(Activity.MOTORCYCLING): " + activity.equals(Activity.MOTORCYCLING));
        System.out.println("(activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC)): " + (activity.equals(Activity.WALKING) || activity.equals(Activity.PICNIC)));
        if (weather.city().equals("tokyo") && activity.equals(Activity.MOTORCYCLING)) {

            System.out.println("time: " + weather.localDate() + " " + weather.hour());
            System.out.println("tokyo preci value for motor: " + preciValue);
        }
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

    public Map<String, CityAllDaysScores> getAllCityAllDayScores() {
        return allCityAllDayScores;
    }

    public CurrentSelection getCurrentSelection() {
        return currentSelection;
    }

    public List<CurrentHourScore> getCurrentHourScores() {
        return hourlyScores;
    }

    public CurrentHourScore getCurrentHourScore() {
        return hourlyScore;
    }
}
