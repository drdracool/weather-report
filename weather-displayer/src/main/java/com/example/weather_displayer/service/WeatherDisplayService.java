package com.example.weather_displayer.service;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.calculateHelper.*;
import com.example.weather_displayer.model.displayHelper.*;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WeatherDisplayService {
    @Autowired private WeatherCalculationService weatherCalculationService;

    Map<String, LocationAllDaysScores> allLocationAllDayScores;

    @PostConstruct
    private void initialize() {
        allLocationAllDayScores = weatherCalculationService.getAllLocationAllDayScores();
    }

    public boolean alreadyAdded(String name) {
        for (var location : allLocationAllDayScores.keySet()) {
            if (location.toLowerCase(Locale.ROOT).equals(name.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    public PreviewWeatherData getWeatherPreview(String location) {
        return weatherCalculationService.getWeatherPreview(location);
    }

    public String getHourlyScoreCalculationEquation() {
        Map<WeatherField, WeatherSubScoreInfo> weatherSubScoreInfoMap = getWeatherSubScoreInfoMap();
        CurrentHourScore currentHourScore = getCurrentHourScore();
        StringBuilder result = new StringBuilder();
        for (var weatherField : weatherSubScoreInfoMap.keySet()) {
            if (!result.isEmpty()) {
                result.append(" + ");
            }
            result.append(weatherSubScoreInfoMap.get(weatherField).weight())
                    .append("%")
                    .append(" × ")
                    .append(currentHourScore.subScores().get(weatherField).score());
        }
        return result + " = ";
    }

    public Map<WeatherField, WeatherSubScoreInfo> getWeatherSubScoreInfoMap() {
        Map<WeatherField, WeatherSubScoreInfo> result = new LinkedHashMap<>();
        for (var weatherField : weatherCalculationService.getCurrentActivityWeatherFields()) {
            result.put(
                    weatherField, weatherCalculationService.getWeatherSubScoreInfo(weatherField));
        }
        return result;
    }

    public List<CurrentHourScore> getCurrentHourScores() {
        return weatherCalculationService.getCurrentHourScores();
    }

    public CurrentHourScore getCurrentHourScore() {
        return weatherCalculationService.getCurrentHourScore();
    }

    public List<CurrentDayAndActivityLocationScore> getCurrentDayAndActivityLocationScores() {
        List<CurrentDayAndActivityLocationScore> result = new ArrayList<>();
        for (var c : allLocationAllDayScores.keySet()) {
            String location = c.substring(0, 1).toUpperCase() + c.substring(1).toLowerCase();
            Integer score = getCurrentDayAndActivityScoreObjectForOneLocation(c).score();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            result.add(
                    new CurrentDayAndActivityLocationScore(
                            location,
                            score,
                            evaluation,
                            c.equals(
                                    weatherCalculationService
                                            .getCurrentSelection()
                                            .getLocation())));
        }
        return result;
    }

    public List<CurrentLocationAndActivityDailyScore> getCurrentLocationAndActivityFiveDayScores() {
        List<CurrentLocationAndActivityDailyScore> result = new ArrayList<>();
        for (var dailyActivitiesScore :
                allLocationAllDayScores
                        .get(weatherCalculationService.getCurrentSelection().getLocation())
                        .getDailyActivitiesScores()) {
            String date = getShortFromLocalDate(dailyActivitiesScore.getDate());
            Integer score =
                    dailyActivitiesScore
                            .getActivitiesScore()
                            .get(weatherCalculationService.getCurrentSelection().getActivity())
                            .score();
            String evaluation = weatherCalculationService.getScoreEvaluation(score);
            int index =
                    allLocationAllDayScores
                            .get(weatherCalculationService.getCurrentSelection().getLocation())
                            .getDailyActivitiesScores()
                            .indexOf(dailyActivitiesScore);
            result.add(
                    new CurrentLocationAndActivityDailyScore(
                            index,
                            date,
                            score,
                            evaluation,
                            index
                                    == weatherCalculationService
                                            .getCurrentSelection()
                                            .getCurrentDay()));
        }
        return result;
    }

    public List<CurrentLocationAndDayActivityScore> getCurrentLocationAndDayActivityScores() {
        List<CurrentLocationAndDayActivityScore> result = new ArrayList<>();
        Map<Activity, ActivityScoreObject> activitiesScore =
                allLocationAllDayScores
                        .get(weatherCalculationService.getCurrentSelection().getLocation())
                        .getDailyActivitiesScores()
                        .get(weatherCalculationService.getCurrentSelection().getCurrentDay())
                        .getActivitiesScore();
        for (var activity : activitiesScore.keySet()) {
            result.add(
                    new CurrentLocationAndDayActivityScore(
                            activity.toString(),
                            activitiesScore.get(activity).score(),
                            weatherCalculationService.getScoreEvaluation(
                                    activitiesScore.get(activity).score()),
                            activity.equals(
                                    weatherCalculationService
                                            .getCurrentSelection()
                                            .getActivity())));
        }
        return result;
    }

    public Set<String> getAllCities() {
        return allLocationAllDayScores.keySet();
    }

    private int getCurrentLocationAndActivityDailyScore() {
        return getCurrentDayAndActivityScoreObjectForOneLocation(
                        weatherCalculationService.getCurrentSelection().getLocation())
                .score();
    }

    private List<String> getCurrentLocationDailyScoreReasons() {
        return getCurrentDayAndActivityScoreObjectForOneLocation(
                        weatherCalculationService.getCurrentSelection().getLocation())
                .reasons();
    }

    private ActivityScoreObject getCurrentDayAndActivityScoreObjectForOneLocation(String location) {
        if (weatherCalculationService.getCurrentSelection().getCurrentDay()
                >= allLocationAllDayScores.get(location).getDailyActivitiesScores().size()) {
            return new ActivityScoreObject(-1, new HashMap<>(), new ArrayList<>());
        }
        return allLocationAllDayScores
                .get(location)
                .getDailyActivitiesScores()
                .get(weatherCalculationService.getCurrentSelection().getCurrentDay())
                .getActivitiesScore()
                .get(weatherCalculationService.getCurrentSelection().getActivity());
    }

    private String getCurrentSelectionLocationName() {
        return allLocationAllDayScores
                .get(weatherCalculationService.getCurrentSelection().getLocation())
                .getName();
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
        int score = getCurrentLocationAndActivityDailyScore();
        String evaluation = weatherCalculationService.getScoreEvaluation(score);
        return new CurrentSelectionDetailedInfo(
                score,
                evaluation,
                getCurrentSelectionLocationName(),
                getCurrentDayLong(),
                getCurrentDayShort(),
                getCurrentLocationDailyScoreReasons());
    }

    public CurrentSelection getCurrentSelection() {
        return weatherCalculationService.getCurrentSelection();
    }
}
