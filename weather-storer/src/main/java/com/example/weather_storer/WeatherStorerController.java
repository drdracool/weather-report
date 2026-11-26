package com.example.weather_storer;

import com.example.core.model.dtos.DailyWeatherDTO;
import com.example.core.model.dtos.HourlyWeatherDTO;
import com.example.core.model.dtos.PreviewWeatherData;
import com.example.weather_storer.service.ProducerApiClient;
import com.example.weather_storer.service.WeatherService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RestController
public class WeatherStorerController {

    @Autowired private WeatherService weatherService;

    @Autowired private ProducerApiClient producerApiClient;

    @GetMapping("/locations")
    public List<String> getCities() {
        return weatherService.getTargetLocationList();
    }

    @GetMapping("/getAllLocationDailyWeather")
    public Map<String, List<DailyWeatherDTO>> getAllLocationDailyWeather() {
        return weatherService.getAllLocationWeather();
    }

    @GetMapping("/getHourlyWeatherByLocationAndDate")
    public List<HourlyWeatherDTO> getHourlyWeatherByLocationAndDate(
            @RequestHeader("location") String location, @RequestHeader("date") String date) {
        return weatherService.getHourlyWeatherByLocationAndDate(location, date);
    }

    @GetMapping("/getWeatherPreview")
    public PreviewWeatherData getWeatherPreview(@RequestHeader("location") String location) {
        return producerApiClient.getWeatherPreview(location);
    }

    @GetMapping("/addNewLocation")
    public List<DailyWeatherDTO> addNewLocation(
            @RequestHeader("location") String location, @RequestHeader("zoneId") String zoneId) {
        return weatherService.addNewLocation(location, zoneId);
    }

    @DeleteMapping("/deleteLocation")
    public void deleteLocation(@RequestHeader("location") String location) {
        weatherService.deleteLocation(location);
    }
}
