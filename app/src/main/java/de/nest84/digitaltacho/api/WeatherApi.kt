package de.nest84.digitaltacho.api


data class CurrentWeather(
    val temperature: Double,
    val weathercode: Int
)

data class WeatherResponse(
    val current_weather: CurrentWeather
)