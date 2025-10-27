package org.freedu.weatherappb6.Model
data class WeatherResponse(
    val name: String,
    val main: Main,
    val weather: List<Weather>
)

data class Main(
    val temp: Double,
    val humidity: Int
)

data class Weather(
    val main: String,        // e.g., "Clear", "Clouds"
    val description: String, // e.g., "clear sky"
    val icon: String
)
