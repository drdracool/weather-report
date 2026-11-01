package com.example.weather_displayer;


import com.example.weather_displayer.service.WeatherDisplayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class TemplateController {
    @Autowired
    WeatherDisplayService weatherDisplayService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("currentSelection", weatherDisplayService.getCurrentSelection());
        model.addAttribute("currentSelectionDetailedInfo", weatherDisplayService.getCurrentSelectionDetailedInfo());

        model.addAttribute("allCities", weatherDisplayService.getAllCities());

        model.addAttribute("currentCityAndActivityFiveDayScores", weatherDisplayService.getCurrentCityAndActivityFiveDayScores());
        model.addAttribute("currentCityAndDayActivityScores", weatherDisplayService.getCurrentCityAndDayActivityScores());
        model.addAttribute("currentDayAndActivityCityScores", weatherDisplayService.getCurrentDayAndActivityCityScores());

        model.addAttribute("currentHourScores", weatherDisplayService.getCurrentHourScores());
        model.addAttribute("currentHourScore", weatherDisplayService.getCurrentHourScore());

        model.addAttribute("activityRatingCriteriaInfo", weatherDisplayService.getActivityRatingCriteriaInfo());
        model.addAttribute("hourlyScoreCalculationEquation", weatherDisplayService.getHourlyScoreCalculationEquation());

        return "index";
    }


}
