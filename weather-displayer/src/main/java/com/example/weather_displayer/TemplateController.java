package com.example.weather_displayer;

import com.example.weather_displayer.model.Activity;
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
    private WeatherDisplayService weatherDisplayService;

    static List<String> searchResults =
            List.of("one", "two", "three", "four", "five");
    static HashMap<Activity, Integer> activityScores = new HashMap<>();
    List<String> cities = new ArrayList<>();
    CurrentSelection currentSelection = new CurrentSelection();

    @PostConstruct
    private void initialize() {
        initializeActivityScores();
        cities = weatherDisplayService.getCityList();
        System.out.println("cities: " + cities);
    }

    private void initializeActivityScores() {
        for (Activity activity : Activity.values()) {
            activityScores.put(activity, 0);
        }
    }


    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("results", searchResults);
        return "index";
    }

    @GetMapping("/search")
    public String search(String q, Model model) {
        var filtered = searchResults
                .stream()
                .filter(s -> s.startsWith(q.toLowerCase()))
                .toList();
        model.addAttribute("results", filtered);
        return "search :: results";
    }

    private Integer getCurrentHour() {
        return LocalDateTime.now().getHour();
    }
}
