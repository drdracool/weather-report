package com.example.weather_displayer.service;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.calculateHelper.*;
import com.example.weather_displayer.model.displayHelper.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class WeatherDisplayService {
    @Autowired
    private WeatherCalculationService weatherCalculationService;

    Map<String, CityAllDaysScores> allCityAllDayScores;

    @PostConstruct
    private void initialize() {
        allCityAllDayScores = weatherCalculationService.getAllCityAllDayScores();
    }

    public void setSelection(String city, String activity, Integer currentDay, Integer currentHour) {
        if (city != null) weatherCalculationService.getCurrentSelection().setCity(city);
        if (activity != null) weatherCalculationService.getCurrentSelection().setActivity(Activity.valueOf(activity));
        if (currentDay != null) weatherCalculationService.getCurrentSelection().setCurrentDay(currentDay);
        if (currentHour != null) weatherCalculationService.getCurrentSelection().setCurrentHour(currentHour);
        weatherCalculationService.recalculateHourlyScores();
    }

    public String getHourlyScoreCalculationEquation() {
        Map<WeatherField, WeatherSubScoreInfo> weatherSubScoreInfoMap = getWeatherSubScoreInfoMap();
        CurrentHourScore currentHourScore = getCurrentHourScore();
        StringBuilder result = new StringBuilder();
        for (var weatherField : weatherSubScoreInfoMap.keySet()) {
            if (!result.isEmpty()) {
                result.append(" + ");
            }
            result.append(weatherSubScoreInfoMap.get(weatherField).weight()).append("%").append(" × ").append(currentHourScore.subScores().get(weatherField).score());
        }
        return result + " = ";
    }

    public Map<WeatherField, WeatherSubScoreInfo> getWeatherSubScoreInfoMap() {
        Map<WeatherField, WeatherSubScoreInfo> result = new LinkedHashMap<>();
        if (getCurrentHourScore().score() != 0) {
            for (var weatherField : weatherCalculationService.getCurrentActivityWeatherFields()) {
                result.put(weatherField, weatherCalculationService.getWeatherSubScoreInfo(weatherField));
            }
            return result;
        }
        return new HashMap<>();
    }

    public List<CurrentHourScore> getCurrentHourScores() {
        return weatherCalculationService.getCurrentHourScores();
    }

    public CurrentHourScore getCurrentHourScore() {
        return weatherCalculationService.getCurrentHourScore();
    }

    public List<CurrentDayAndActivityCityScore> getCurrentDayAndActivityCityScores() {
        List<CurrentDayAndActivityCityScore> result = new ArrayList<>();
        for (var c : allCityAllDayScores.keySet()) {
            String city = c.substring(0, 1).toUpperCase() + c.substring(1).toLowerCase();
            Integer score = getCurrentDayAndActivityScoreObjectForOneCity(c).score();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            result.add(new CurrentDayAndActivityCityScore(city, score, evaluation, c.equals(weatherCalculationService.getCurrentSelection().getCity())));
        }
        return result;
    }

    public List<CurrentCityAndActivityDailyScore> getCurrentCityAndActivityFiveDayScores() {
        List<CurrentCityAndActivityDailyScore> result = new ArrayList<>();
        for (var dailyActivitiesScore : allCityAllDayScores.get(weatherCalculationService.getCurrentSelection().getCity()).getDailyActivitiesScores()) {
            String date = getShortFromLocalDate(dailyActivitiesScore.getDate());
            Integer score = dailyActivitiesScore.getActivitiesScore().get(weatherCalculationService.getCurrentSelection().getActivity()).score();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            int index = allCityAllDayScores.get(weatherCalculationService.getCurrentSelection().getCity()).getDailyActivitiesScores().indexOf(dailyActivitiesScore);
            result.add(new CurrentCityAndActivityDailyScore(index, date, score, evaluation, index == weatherCalculationService.getCurrentSelection().getCurrentDay()));
        }
        return result;
    }

    public List<CurrentCityAndDayActivityScore> getCurrentCityAndDayActivityScores() {
        List<CurrentCityAndDayActivityScore> result = new ArrayList<>();
        Map<Activity, ActivityScoreObject> activitiesScore = allCityAllDayScores.get(weatherCalculationService.getCurrentSelection().getCity()).getDailyActivitiesScores().get(weatherCalculationService.getCurrentSelection().getCurrentDay()).getActivitiesScore();
        for (var activity : activitiesScore.keySet()) {
            result.add(new CurrentCityAndDayActivityScore(activity.toString(), activitiesScore.get(activity).score(), weatherCalculationService.getScoreEvaluation(activitiesScore.get(activity).score()), activity.equals(weatherCalculationService.getCurrentSelection().getActivity())));
        }
        return result;
    }

    public Set<String> getAllCities() {
        return allCityAllDayScores.keySet();
    }

    private int getCurrentCityAndActivityDailyScore() {
        return getCurrentDayAndActivityScoreObjectForOneCity(weatherCalculationService.getCurrentSelection().getCity()).score();
    }

    private List<String> getCurrentCityDailyScoreReasons() {
        return getCurrentDayAndActivityScoreObjectForOneCity(weatherCalculationService.getCurrentSelection().getCity()).reasons();
    }

    private ActivityScoreObject getCurrentDayAndActivityScoreObjectForOneCity(String city) {
        System.out.println("city: " + city);
        System.out.println("citiesFiveDayScores.get(city).getDailyActivitiesScores(): " + allCityAllDayScores.get(city).getDailyActivitiesScores().size());
        System.out.println("weatherCalculationService.getCurrentSelection().getCurrentDay(): " + weatherCalculationService.getCurrentSelection().getCurrentDay());
        if (weatherCalculationService.getCurrentSelection().getCurrentDay() >= allCityAllDayScores.get(city).getDailyActivitiesScores().size()) {
            return new ActivityScoreObject(-1, new HashMap<>(), new ArrayList<>());
        }
        return allCityAllDayScores.get(city).getDailyActivitiesScores().get(weatherCalculationService.getCurrentSelection().getCurrentDay()).getActivitiesScore().get(weatherCalculationService.getCurrentSelection().getActivity());
    }

    private String getCurrentSelectionCityName() {
        return allCityAllDayScores.get(weatherCalculationService.getCurrentSelection().getCity()).getName();
    }

    private String getCurrentDayLong() {
        LocalDate localDate = weatherCalculationService.getCurrentLocalDate();
        String day = localDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String date = String.valueOf(localDate.getDayOfMonth());
        String month = localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return day + ", " + date + " " + month;
    }

    private String getCurrentDayShort() {
        return getShortFromLocalDate(weatherCalculationService.getCurrentLocalDate());
    }

    private String getShortFromLocalDate(LocalDate localDate) {
        String day = localDate.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String date = String.valueOf(localDate.getDayOfMonth());
        return day + " " + date;
    }

    public CurrentSelectionDetailedInfo getCurrentSelectionDetailedInfo() {
        int score = getCurrentCityAndActivityDailyScore();
        String evaluation = weatherCalculationService.getScoreEvaluation(score);
        return new CurrentSelectionDetailedInfo(score,
                                                evaluation,
                                                getCurrentSelectionCityName(),
                                                getCurrentDayLong(),
                                                getCurrentDayShort(),
                                                getCurrentCityDailyScoreReasons());
    }

    public CurrentSelection getCurrentSelection() {
        return weatherCalculationService.getCurrentSelection();
    }
}
