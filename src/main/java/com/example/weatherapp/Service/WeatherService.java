package com.example.weatherapp.Service;

import com.example.weatherapp.DTO.WeatherResponse;
import com.example.weatherapp.Entity.City;
import com.example.weatherapp.Entity.WeatherRecord;
import com.example.weatherapp.Repository.CityRepository;
import com.example.weatherapp.Repository.WeatherRecordRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final CityRepository cityRepository;
    private final WeatherRecordRepository weatherRecordRepository;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;


    public WeatherResponse getCurrentWeather(String cityName){
        try{

            String encodedCity = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
            String url = String.format("%s?q=%s&appid=%s&units=metric", apiUrl, cityName, apiKey);

            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> responseMap = restTemplate.getForObject(url, Map.class);

            if (responseMap == null){
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No response from weather API");
            }

            Map<String, Object> coordMap = (Map<String, Object>) responseMap.get("coord");
            Map<String, Object> sysMap = (Map<String, Object>) responseMap.get("sys");
            Map<String, Object> mainMap = (Map<String, Object>) responseMap.get("main");
            Map<String, Object> windMap = (Map<String, Object>) responseMap.get("wind");

            if (coordMap == null || sysMap == null || mainMap == null || windMap == null){
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unexpected response format from weather API");
            }

            double latitude  = ((Number) coordMap.get("lat")).doubleValue();
            double longitude = ((Number) coordMap.get("lon")).doubleValue();
            String country = (String) sysMap.get("country");
            String resolvedCityName = (String) responseMap.get("name");

            City city = cityRepository.findByNameIgnoreCase(resolvedCityName)
                    .orElseGet(() -> cityRepository.save(
                            City.builder()
                                    .name(resolvedCityName)
                                    .country(country)
                                    .latitude(latitude)
                                    .longitude(longitude)
                                    .build()
                    ));

            double temperature = ((Number) mainMap.get("temp")).doubleValue();
            int humidity = ((Number) mainMap.get("humidity")).intValue();
            int pressure = ((Number) mainMap.get("pressure")).intValue();
            double windSpeed = windMap.get("speed") != null ? ((Number) windMap.get("speed")).doubleValue() : 0.0;

            WeatherRecord record = WeatherRecord.builder()
                    .city(city)
                    .timestamp(LocalDateTime.now())
                    .temperature(temperature)
                    .humidity(humidity)
                    .pressure(pressure)
                    .windSpeed(windSpeed)
                    .rawJson(responseMap.toString())
                    .build();

            weatherRecordRepository.save(record);

            return WeatherResponse.builder()
                    .city(city.getName())
                    .timestamp(record.getTimestamp())
                    .temperature(record.getTemperature())
                    .humidity(record.getHumidity())
                    .pressure(record.getPressure())
                    .windSpeed(record.getWindSpeed())
                    .build();
        }catch (HttpClientErrorException.NotFound ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "City not found");
        }catch (HttpClientErrorException.Unauthorized ex){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API Key for weather service");
        }catch (HttpClientErrorException ex){
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Weather API error: " + ex.getStatusText());
        }catch (Exception ex){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch weather: " + ex.getMessage());
        }
    }


}
