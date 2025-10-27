package org.freedu.weatherappb6.network

import org.freedu.weatherappb6.Model.WeatherResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("data/2.5/weather")
    fun getWeather(
        @Query("q") city : String,
        @Query("appid") apiKey : String,
        @Query("units") units : String = "metric"
    ): Call<WeatherResponse>

}