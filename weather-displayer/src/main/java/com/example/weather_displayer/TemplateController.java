package com.example.weather_displayer;

import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.CityFiveDayScore;
import com.example.weather_displayer.model.CurrentSelection;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Controller
@RequestMapping("/")
public class TemplateController {

    @Autowired
    private WeatherCalculationService weatherCalculationService;

    static HashMap<Activity, Integer> activityScores = new HashMap<>();
    CurrentSelection currentSelection = new CurrentSelection();
    HashMap<String, CityFiveDayScore> citiesFiveDayScores;

    @PostConstruct
    private void initialize() {
        citiesFiveDayScores = weatherCalculationService.getCitiesFiveDayScores();
        currentSelection = new CurrentSelection(citiesFiveDayScores.keySet().stream().findFirst().orElse(null), Activity.WALKING, getCurrentHour());
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("cities", citiesFiveDayScores.keySet());
        model.addAttribute("currentSelection", currentSelection);
        return "index";
    }

    private Integer getCurrentHour() {
        return LocalDateTime.now().getHour();
    }
}
