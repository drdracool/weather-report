package com.example.weather_displayer;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.ActivityScoreObject;
import com.example.weather_displayer.model.CityFiveDayScore;
import com.example.weather_displayer.model.CurrentSelection;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class WeatherDisplayService {
    @Autowired
    private WeatherCalculationService weatherCalculationService;

    CurrentSelection currentSelection = new CurrentSelection();
    HashMap<String, CityFiveDayScore> citiesFiveDayScores;

    @PostConstruct
    private void initialize() {
        citiesFiveDayScores = weatherCalculationService.getCitiesFiveDayScores();
        currentSelection = new CurrentSelection(citiesFiveDayScores.keySet().stream().findFirst().orElse(null), Activity.WALKING, 0, getCurrentHour());
    }

    public Map<String, Integer> getFiveDayDailyScores() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (var dailyActivitiesScore : citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores()) {
            String date = getShortFromLocalDate(dailyActivitiesScore.getDate());
            Integer score = dailyActivitiesScore.getActivitiesScore().get(currentSelection.getActivity()).getScore();
            result.put(date, score);
        }
        return result;
    }

    public Map<String, Integer> getCurrentCityAndDayActivityScores() {
        Map<String, Integer> result = new LinkedHashMap<>();
        Map<Activity, ActivityScoreObject> activitiesScore = citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore();
        for (var activity : activitiesScore.keySet()) {
            result.put(activity.toString(), activitiesScore.get(activity).getScore());
        }
        return result;
    }

    public Set<String> getAllCities() {
        return citiesFiveDayScores.keySet();
    }

    public int getCurrentCityAndActivityDailyScore() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore().get(currentSelection.getActivity()).getScore();
    }

    public List<String> getCurrentCityDailyScoreReasons() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore().get(currentSelection.getActivity()).getReasons();
    }

    public String getCurrentSelectionCityName() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getName();
    }

    public String getCurrentDayLong() {
        LocalDate localDate = citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getDate();
        String day = localDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String date = String.valueOf(localDate.getDayOfMonth());
        String month = localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return day + ", " + date + " " + month;
    }

    public String getCurrentDayShort() {
        LocalDate localDate = citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getDate();
        return getShortFromLocalDate(localDate);
    }

    private String getShortFromLocalDate(LocalDate localDate) {
        String day = localDate.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String date = String.valueOf(localDate.getDayOfMonth());
        return day + " " + date;
    }

    public String getDailyScoreEvaluation() {
        int score = getCurrentCityAndActivityDailyScore();
        if (score >= 70) {
            return "Good";
        } else if (score >= 45) {
            return "Fair";
        } else {
            return "Poor";
        }
    }

    public CurrentSelection getCurrentSelection() {
        return currentSelection;
    }

    private Integer getCurrentHour() {
        return LocalDateTime.now().getHour();
    }
}
