package com.example.weather_storer;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.weather_storer.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Controller
@RestController
public class WeatherStorerController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/cities")
    public List<String> getCities() {
        return weatherService.getTargetCityList();
    }

    @GetMapping("/getAllCityDailyWeather")
    public Map<String, List<DailyWeatherDTO>> getAllCityDailyWeather(){
        return weatherService.getAllCityWeather();
    }

    @GetMapping("/getHourlyWeatherByCityAndDate")
    public List<HourlyWeatherDTO> getHourlyWeatherByCityAndDate(@RequestHeader("city") String city,
                                                                @RequestHeader("date") String date){
        return weatherService.getHourlyWeatherByCityAndDate(city, date);
    }
}
