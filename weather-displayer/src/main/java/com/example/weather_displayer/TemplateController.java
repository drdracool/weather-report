package com.example.weather_displayer;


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
        model.addAttribute("currentCityAndActivityDailyScore", weatherDisplayService.getCurrentCityAndActivityDailyScore());
        model.addAttribute("currentCityDailyScoreReasons", weatherDisplayService.getCurrentCityDailyScoreReasons());
        model.addAttribute("dailyScoreEvaluation", weatherDisplayService.getDailyScoreEvaluation());
        model.addAttribute("allCities", weatherDisplayService.getAllCities());
        model.addAttribute("currentSelectionCityName", weatherDisplayService.getCurrentSelectionCityName());
        model.addAttribute("currentDayLong", weatherDisplayService.getCurrentDayLong());
        model.addAttribute("currentDayShort", weatherDisplayService.getCurrentDayShort());
        model.addAttribute("fiveDayDailyScores", weatherDisplayService.getFiveDayDailyScores());
        model.addAttribute("currentCityAndDayActivityScores", weatherDisplayService.getCurrentCityAndDayActivityScores());
        return "index";
    }


}
