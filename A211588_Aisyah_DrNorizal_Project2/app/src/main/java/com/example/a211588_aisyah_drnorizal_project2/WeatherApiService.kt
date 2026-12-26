package com.example.a211588_aisyah_drnorizal_project2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_URL = "https://api.open-meteo.com/"

/** The API "menu": which URL to call and which parameters to send. */
interface WeatherApiService {

    @GET("v1/forecast")                    // path added to BASE_URL
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,      // ?latitude=...
        @Query("longitude") longitude: Double,    // &longitude=...
        @Query("current") current: String =
            "temperature_2m,relative_humidity_2m,shortwave_radiation,weather_code,is_day",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

/**
 * ONE Retrofit object for the whole app (singleton).
 * GsonConverterFactory turns the JSON text into WeatherResponse.
 * "by lazy" = only created the first time it is used.
 */
object WeatherApi {
    val service: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}
