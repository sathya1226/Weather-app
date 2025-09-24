package com.example.weatherapp.Repository;

import com.example.weatherapp.Entity.City;
import com.example.weatherapp.Entity.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherRecordRepository extends JpaRepository<WeatherRecord, Long> {
    List<WeatherRecord> findByCityAndTimestampBetween(City city, LocalDateTime start, LocalDateTime end);
}
