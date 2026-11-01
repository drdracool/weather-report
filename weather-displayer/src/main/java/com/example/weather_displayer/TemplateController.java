package com.example.weather_displayer;


import com.example.weather_displayer.service.WeatherDisplayService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
        weatherDisplayService.setSelection(city, activity, currentDay, currentHour);

        model.addAttribute("allCities", weatherDisplayService.getAllCities());
        model.addAttribute("currentSelection", weatherDisplayService.getCurrentSelection());
        model.addAttribute("currentSelectionDetailedInfo", weatherDisplayService.getCurrentSelectionDetailedInfo());

        model.addAttribute("currentCityAndActivityFiveDayScores", weatherDisplayService.getCurrentCityAndActivityFiveDayScores());
        model.addAttribute("currentCityAndDayActivityScores", weatherDisplayService.getCurrentCityAndDayActivityScores());
        model.addAttribute("currentDayAndActivityCityScores", weatherDisplayService.getCurrentDayAndActivityCityScores());

        model.addAttribute("currentHourScores", weatherDisplayService.getCurrentHourScores());
        model.addAttribute("currentHourScore", weatherDisplayService.getCurrentHourScore());

        model.addAttribute("activityRatingCriteriaInfo", weatherDisplayService.getWeatherSubScoreInfoMap());
        model.addAttribute("hourlyScoreCalculationEquation", weatherDisplayService.getHourlyScoreCalculationEquation());

        return "index";
    }

}
