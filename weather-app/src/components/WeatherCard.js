import React from "react";

function WeatherCard({ weather }){
    return(
        <div className="weather-card">
            <h2>{weather.city}</h2>
            <p>{new Date(weather.timestamp).toLocaleString()}</p>
            <p>Temperature: {weather.temperature} °C</p>
            <p>Humidity: {weather.humidity}%</p>
            <p>Wind Speed: {weather.windSpeed} m/s</p>
            <p>Pressure: {weather.pressure} hPa</p>
        </div>
    );
}

export default WeatherCard;