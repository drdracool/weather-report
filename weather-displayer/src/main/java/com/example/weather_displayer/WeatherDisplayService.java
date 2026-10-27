package com.example.weather_displayer;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.CityFiveDayScore;
import com.example.weather_displayer.model.CurrentSelection;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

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

    public Set<String> getAllCities() {
        System.out.println("all cities size: " + citiesFiveDayScores.keySet().size());
        return citiesFiveDayScores.keySet();
    }

    public int getCurrentCityDailyScore() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore().get(currentSelection.getActivity()).getScore();
    }

    public List<String> getCurrentCityDailyScoreReasons() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getDailyActivitiesScores().get(currentSelection.getCurrentDay()).getActivitiesScore().get(currentSelection.getActivity()).getReasons();
    }

    public String getCurrentSelectionCityName() {
        return citiesFiveDayScores.get(currentSelection.getCity()).getName();
    }

    public String getDailyScoreEvaluation() {
        int score = getCurrentCityDailyScore();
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
