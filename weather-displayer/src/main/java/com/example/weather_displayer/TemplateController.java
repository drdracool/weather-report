package com.example.weather_displayer;


import com.example.weather_displayer.model.Activity;
import com.example.weather_displayer.model.CityForm;
import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import com.example.weather_displayer.service.WeatherDisplayService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/")
public class TemplateController {
    @Autowired
    WeatherDisplayService weatherDisplayService;

    @GetMapping("/")
    public String index(@RequestParam(required = false) String city,
                        @RequestParam(required = false) String activity,
                        @RequestParam(required = false) Integer currentDay,
                        @RequestParam(required = false) Integer currentHour,
                        Model model) {
        System.out.println("index called");
        weatherDisplayService.setSelection(city, activity, currentDay, currentHour);
        populateModel(model);
        return "index";
    }

    @PostMapping("/cities")
    public ResponseEntity<String> addCity(@RequestParam String name) {
        System.out.println("/cities called: " + name);
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return ResponseEntity.badRequest().body("City name is required");
        }
        try {

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Could not add city: " + trimmed);
        }
        return ResponseEntity.ok().header("X-Redirect", url(weatherDisplayService.getCurrentSelection(), trimmed)).body("");
    }

    @DeleteMapping("/cities")
    public ResponseEntity<Void> deleteCity(@RequestParam String name) {
        System.out.println("received delete request: " + name);
        name = name.toLowerCase(Locale.ROOT);
        List<String> before = new ArrayList<>(weatherDisplayService.getAllCities());
        String next = nextCityAfterDelete(before, name);
        System.out.println("next: " + next);

        boolean wasSelected = name.equals(weatherDisplayService.getCurrentSelection().getCity());
        System.out.println("weatherDisplayService.getCurrentSelection().getCity(): " + weatherDisplayService.getCurrentSelection().getCity());
        System.out.println("wasSelected: " + wasSelected);
//        delete

        if (wasSelected) {
            String url = "/?city=tokyo&activity=WALKING&currentDay=0&currentHour=11";
            return ResponseEntity.ok().header("X-Redirect", url).build();
        }

        return ResponseEntity.ok().build();
    }

    private String nextCityAfterDelete(List<String> before, String deleted) {
        int index = before.indexOf(deleted);
        if (index == -1) return before.isEmpty() ? null : before.getFirst();

        if (index + 1 < before.size()) return before.get(index + 1);
        if (index > 0) return before.get(index - 1);
        return null;
    }

    private void populateModel(Model model) {
        model.addAttribute("allCities", weatherDisplayService.getAllCities());
        model.addAttribute("currentSelection", weatherDisplayService.getCurrentSelection());
        model.addAttribute("currentSelectionDetailedInfo", weatherDisplayService.getCurrentSelectionDetailedInfo());

        model.addAttribute("cityForm", new CityForm());

        model.addAttribute("currentCityAndActivityFiveDayScores", weatherDisplayService.getCurrentCityAndActivityFiveDayScores());
        model.addAttribute("currentCityAndDayActivityScores", weatherDisplayService.getCurrentCityAndDayActivityScores());
        model.addAttribute("currentDayAndActivityCityScores", weatherDisplayService.getCurrentDayAndActivityCityScores());

        model.addAttribute("currentHourScores", weatherDisplayService.getCurrentHourScores());
        model.addAttribute("currentHourScore", weatherDisplayService.getCurrentHourScore());

        model.addAttribute("activityRatingCriteriaInfo", weatherDisplayService.getWeatherSubScoreInfoMap());
        model.addAttribute("hourlyScoreCalculationEquation", weatherDisplayService.getHourlyScoreCalculationEquation());
    }

    private String url(CurrentSelection currentSelection, String city) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("city", city)
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build().toUriString();
    }

}
