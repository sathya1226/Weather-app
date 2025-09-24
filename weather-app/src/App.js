import React, { useState } from "react";
import SearchBar from "./components/SearchBar";
import WeatherCard from "./components/WeatherCard";
import "./App.css";

function App(){
  const [weather, setWeather] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const fetchWeather = async (city) => {
    try{
      setLoading(true);
      setError("");

      const username = "user";
      const password = "admin123";
      const basicAuth = btoa(`${username}:${password}`);

      const response = await fetch(
        `http://localhost:8080/api/weather/current/${city}`,
        {
          method: "GET",
          headers: {
            "Authorization": `Basic ${basicAuth}`,
            "Content-Type": "application/json",
          },
        }
      );
      if(!response.ok) {
        const errorBody = await response.json().catch(() => null);
        throw new error(errorBody?.message || "City not found!");
      }
      const data = await response.json();
      setWeather(data);
    }catch (err){
      setError(err.message);
      setWeather(null);
    }finally{
      setLoading(false);
    }
  };

  return(
    <div className="app">
      <h1 className="title">Weather App</h1>
      <SearchBar onSearch={fetchWeather} />
      {loading && <p className="loading">Loading...</p>}
      {error && <p className="error">{error}</p>}
      {weather && <WeatherCard weather = {weather} />}
    </div>
  )
};

export default App;