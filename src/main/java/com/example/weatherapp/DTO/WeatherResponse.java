package com.example.weatherapp.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherResponse {

    private String city;
    private LocalDateTime timestamp;
    private Double temperature;
    private Integer humidity;
    private Double windSpeed;
    private Integer pressure;
}
