package com.example.ecoriego

data class Plant(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val indoor: Boolean,
    val lastWatering: String = "Nunca",
    val waterings: Int = 0,
    val history: List<String> = emptyList()
)

data class WeatherResponse(
    val main: MainWeather
)

data class MainWeather(
    val temp: Double,
    val humidity: Int
)
