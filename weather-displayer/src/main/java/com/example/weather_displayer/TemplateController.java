package com.example.weather_displayer;

import com.example.core.model.dtos.PreviewWeatherData;
import com.example.weather_displayer.model.LocationForm;
import com.example.weather_displayer.model.calculateHelper.CurrentSelection;
import com.example.weather_displayer.service.WeatherCalculationService;
import com.example.weather_displayer.service.WeatherDisplayService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/")
public class TemplateController {
    @Autowired WeatherDisplayService weatherDisplayService;

    @Autowired WeatherCalculationService weatherCalculationService;

    private static final String REDIRECT_HEADER = "X-Redirect";
    private static final String NOT_FOUND = "NOT_FOUND";

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String activity,
            @RequestParam(required = false) Integer currentDay,
            @RequestParam(required = false) Integer currentHour,
            Model model) {
        System.out.println("index called");
        weatherCalculationService.setSelection(location, activity, currentDay, currentHour);
        populateModel(model);
        return "index";
    }

    @GetMapping("/getWeatherPreview")
    public String getWeatherPreview(@RequestParam String name, Model model) {
        System.out.println("/getWeatherPreview called: " + name);
        name = normalize(name);
        model.addAttribute("query", name);

        try {
            PreviewWeatherData response = weatherDisplayService.getWeatherPreview(name);
            model.addAttribute("weather", response);
            model.addAttribute("alreadyAdded", weatherDisplayService.alreadyAdded(name));
        } catch (Exception e) {
            System.out.println("weather lookup failed for " + name);
            System.out.println(e);
            model.addAttribute("error", NOT_FOUND);
            return "modal :: modal-error";
        }
        return "modal :: modal";
    }

    @PostMapping("/locations")
    public ResponseEntity<Void> addLocation(
            @RequestParam String name, @RequestParam String zoneId, Model model) {
        System.out.println("zoneId in template controller: " + zoneId);
        String location = normalize(name);
        weatherCalculationService.addNewLocation(location, zoneId);
        return redirectTo(url(weatherCalculationService.getCurrentSelection(), location));
    }

    @DeleteMapping("/locations")
    public ResponseEntity<Void> deleteLocation(@RequestParam String name) {
        System.out.println("received delete request: " + name);
        name = normalize(name);
        List<String> before = new ArrayList<>(weatherDisplayService.getAllCities());
        String next = nextLocationAfterDelete(before, name);
        System.out.println("next: " + next);

        boolean wasSelected =
                name.equals(weatherCalculationService.getCurrentSelection().getLocation());
        System.out.println("wasSelected: " + wasSelected);

        weatherCalculationService.deleteLocation(name);

        if (!wasSelected) {
            return ResponseEntity.ok().build();
        }
        return redirectTo(
                next == null ? "/" : url(weatherCalculationService.getCurrentSelection(), next));
    }

    private ResponseEntity<Void> redirectTo(String url) {
        return ResponseEntity.ok().header(REDIRECT_HEADER, url).build();
    }

    private String nextLocationAfterDelete(List<String> before, String deleted) {
        int index = before.indexOf(deleted);
        if (index == -1) return before.isEmpty() ? null : before.getFirst();

        if (index + 1 < before.size()) return before.get(index + 1);
        if (index > 0) return before.get(index - 1);
        return null;
    }

    private void populateModel(Model model) {
        model.addAttribute("allCities", weatherDisplayService.getAllCities());
        model.addAttribute("currentSelection", weatherCalculationService.getCurrentSelection());
        model.addAttribute(
                "currentSelectionDetailedInfo",
                weatherDisplayService.getCurrentSelectionDetailedInfo());

        model.addAttribute("locationForm", new LocationForm());

        model.addAttribute(
                "currentLocationAndActivityFiveDayScores",
                weatherDisplayService.getCurrentLocationAndActivityFiveDayScores());
        model.addAttribute(
                "currentLocationAndDayActivityScores",
                weatherDisplayService.getCurrentLocationAndDayActivityScores());
        model.addAttribute(
                "currentDayAndActivityLocationScores",
                weatherDisplayService.getCurrentDayAndActivityLocationScores());

        model.addAttribute("currentHourScores", weatherDisplayService.getCurrentHourScores());
        model.addAttribute("currentHourScore", weatherDisplayService.getCurrentHourScore());

        model.addAttribute(
                "activityRatingCriteriaInfo", weatherDisplayService.getWeatherSubScoreInfoMap());
        model.addAttribute(
                "hourlyScoreCalculationEquation",
                weatherDisplayService.getHourlyScoreCalculationEquation());
    }

    private String url(CurrentSelection currentSelection, String location) {
        return UriComponentsBuilder.fromPath("/")
                .queryParam("location", location)
                .queryParam("activity", currentSelection.getActivity())
                .queryParam("currentDay", currentSelection.getCurrentDay())
                .queryParam("currentHour", currentSelection.getCurrentHour())
                .build()
                .toUriString();
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
