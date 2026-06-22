package com.example.ecoriego

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("weather")
    suspend fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherResponse
}

object WeatherRepository {

    private const val API_KEY =
        "a767876964eba396fc1b72601ba70700"

    private val api =
        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(WeatherApi::class.java)

    suspend fun getWeather(
        city: String
    ): WeatherResponse {

        return api.getWeather(
            city = city,
            apiKey = API_KEY
        )
    }
}
