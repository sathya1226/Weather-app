package com.example.weatherapp.Controller;

import com.example.weatherapp.DTO.WeatherResponse;
import com.example.weatherapp.Service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
@CrossOrigin("*")
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping("/current/{city}")
    public WeatherResponse getCurrentWeather(@PathVariable String city){
        return weatherService.getCurrentWeather(city);
    }

}
