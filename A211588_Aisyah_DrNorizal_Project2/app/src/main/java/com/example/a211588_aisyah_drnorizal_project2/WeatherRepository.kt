package com.example.a211588_aisyah_drnorizal_project2

/**
 * WEATHER REPOSITORY (Project 2 - Web API)
 * Same idea as BillRepository: the ViewModel asks the repository,
 * and the repository gets the data (here: from the internet with Retrofit).
 */
class WeatherRepository(
    private val apiService: WeatherApiService = WeatherApi.service
) {
    suspend fun getWeather(latitude: Double, longitude: Double): WeatherResponse =
        apiService.getCurrentWeather(latitude, longitude)
}
