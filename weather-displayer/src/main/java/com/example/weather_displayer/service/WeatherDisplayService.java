package com.example.weather_displayer.service;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.calculateHelper.ActivityScoreObject;
import com.example.weather_displayer.model.calculateHelper.CityFiveDayScore;
import com.example.weather_displayer.model.calculateHelper.CurrentSelectionHourlyWeatherScore;
import com.example.weather_displayer.model.displayHelper.CurrentSelection;
import com.example.weather_displayer.model.displayHelper.CurrentCityAndActivityDailyScore;
import com.example.weather_displayer.model.displayHelper.CurrentCityAndDayActivityScore;
import com.example.weather_displayer.model.displayHelper.CurrentDayAndActivityCityScore;
import com.example.weather_displayer.model.displayHelper.CurrentSelectionDetailedInfo;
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

    CurrentSelection currentSelection = new CurrentSelection();
    Map<String, CityFiveDayScore> citiesFiveDayScores;

    @PostConstruct
    private void initialize() {
        citiesFiveDayScores = weatherCalculationService.getCitiesFiveDayScores();
        currentSelection = weatherCalculationService.getCurrentSelection();
    }

    public List<CurrentSelectionHourlyWeatherScore> getCurrentSelectionHourlyWeatherScores() {
        return weatherCalculationService.getCurrentSelectionHourlyWeatherScores();
    }

    public List<CurrentDayAndActivityCityScore> getCurrentDayAndActivityCityScores() {
        List<CurrentDayAndActivityCityScore> result = new ArrayList<>();
        for (var c : citiesFiveDayScores.keySet()) {
            String city = c.substring(0, 1).toUpperCase() + c.substring(1).toLowerCase();
            Integer score = getCurrentDayAndActivityScoreObjectForOneCity(c).getScore();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            result.add(new CurrentDayAndActivityCityScore(city, score, evaluation, c.equals(currentSelection.getCity())));
        }
        return result;
    }

    public List<CurrentCityAndActivityDailyScore> getCurrentCityAndActivityFiveDayScores() {
        List<CurrentCityAndActivityDailyScore> result = new ArrayList<>();
        for (var dailyActivitiesScore : citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores()) {
            String date = getShortFromLocalDate(dailyActivitiesScore.getDate());
            Integer score = dailyActivitiesScore.getActivitiesScore().get(currentSelection.getActivity()).getScore();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            int index = citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().indexOf(dailyActivitiesScore);
            result.add(new CurrentCityAndActivityDailyScore(date, score, evaluation, index == currentSelection.getCurrentDay()));
        }
        return result;
    }

    public List<CurrentCityAndDayActivityScore> getCurrentCityAndDayActivityScores() {
        List<CurrentCityAndDayActivityScore> result = new ArrayList<>();
        Map<Activity, ActivityScoreObject> activitiesScore = citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore();
        for (var activity : activitiesScore.keySet()) {
            result.add(new CurrentCityAndDayActivityScore(activity.toString(), activitiesScore.get(activity).getScore(), weatherCalculationService.getScoreEvaluation(activitiesScore.get(activity).getScore()), activity.equals(currentSelection.getActivity())));
        }
        return result;
    }

    public Set<String> getAllCities() {
        return citiesFiveDayScores.keySet();
    }

    private int getCurrentCityAndActivityDailyScore() {
        return getCurrentDayAndActivityScoreObjectForOneCity(currentSelection.getCity()).getScore();
    }

    private List<String> getCurrentCityDailyScoreReasons() {
        return getCurrentDayAndActivityScoreObjectForOneCity(currentSelection.getCity()).getReasons();
    }

    private ActivityScoreObject getCurrentDayAndActivityScoreObjectForOneCity(String city) {
        return citiesFiveDayScores.get(city).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore().get(currentSelection.getActivity());
    }

    private String getCurrentSelectionCityName() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getName();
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
        return currentSelection;
    }
}
