# Weather Information App (JavaFX)

## Overview
This JavaFX application provides real-time weather updates and a short-term forecast using the OpenWeatherMap API.
It includes input validation, error handling, unit toggles, weather icons, search history with timestamps, and dynamic backgrounds based on time of day.

## Features
- Real-time weather data (temperature, humidity, wind speed, conditions)
- Weather icons (OpenWeather icon endpoint)
- Short-term forecast display
- Unit conversion toggle (Celsius/metric vs Fahrenheit/imperial)
- Search history (last 10 searches with timestamps)
- Dynamic background (morning/day/evening/night gradients)
- Error handling for invalid input and failed API requests

## Requirements
- Java 17+
- Maven
- OpenWeatherMap API key

## How to Run
1. Create an API key at https://openweathermap.org/api
2. Open `WeatherApp.java` and set:
   `private static final String API_KEY = "YOUR_KEY";`
3. Run:
   `mvn clean javafx:run`

## How to Use
- Enter a city name (e.g., "Lagos") and click Search.
- Click the unit button to switch between:
  - Celsius + m/s
  - Fahrenheit + mph
- View your recent searches in the history panel.

## Notes
- Forecast data is shown using the 5-day/3-hour OpenWeather endpoint.
- If API errors occur, the app displays a clear error dialog.
