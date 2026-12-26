package com.example.a211588_aisyah_drnorizal_project2

import com.google.gson.annotations.SerializedName

/*
 * DATA FROM THE INTERNET (Project 2 - Web API)
 * These data classes match the JSON that Open-Meteo sends back.
 * Gson reads the JSON and fills these classes automatically.
 *
 * Example JSON:
 * {
 *   "latitude": 2.93, "longitude": 101.78, "timezone": "Asia/Kuala_Lumpur",
 *   "current": { "time": "2026-12-14T15:00", "temperature_2m": 31.5,
 *                "relative_humidity_2m": 65, "shortwave_radiation": 450.0,
 *                "weather_code": 3, "is_day": 1 }
 * }
 */

/** The whole JSON response. */
data class WeatherResponse(
    val latitude: Double?,
    val longitude: Double?,
    val timezone: String?,
    val current: CurrentWeather?
)

/** The "current" part of the JSON. @SerializedName = the exact JSON key name. */
data class CurrentWeather(
    val time: String?,
    @SerializedName("temperature_2m") val temperature: Double?,         // °C
    @SerializedName("relative_humidity_2m") val humidity: Int?,          // %
    @SerializedName("shortwave_radiation") val solarRadiation: Double?,  // W/m² (sunlight energy)
    @SerializedName("weather_code") val weatherCode: Int?,               // WMO weather code
    @SerializedName("is_day") val isDay: Int?                            // 1 = day, 0 = night
)

/**
 * The 3 possible states of the Energy Weather screen
 * (same pattern as the Mars Photos codelab).
 */
sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val weather: CurrentWeather,
        val placeName: String,
        val latitude: Double,
        val longitude: Double
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

/** Turns the WMO weather code into words. */
fun weatherDescription(code: Int?): String = when (code) {
    0 -> "☀️ Clear sky"
    1, 2, 3 -> "⛅ Partly cloudy"
    45, 48 -> "🌫️ Foggy"
    in 51..67 -> "🌧️ Rain"
    in 80..82 -> "🌦️ Rain showers"
    in 95..99 -> "⛈️ Thunderstorm"
    else -> "🌤️ Unknown"
}

/** How strong the sunlight is right now (for solar energy). */
fun solarLevel(radiation: Double?): String = when {
    radiation == null -> "Unknown"
    radiation < 200 -> "Low"
    radiation < 500 -> "Medium"
    else -> "High"
}

/** SDG 7 tip based on today's temperature. */
fun weatherEnergyTip(temperature: Double?): String = when {
    temperature == null -> "Check your usage regularly to save energy."
    temperature >= 32 -> "Hot day! Set the aircond to 25°C and close curtains to keep the room cool."
    temperature >= 28 -> "Warm day. Try a fan first before switching on the aircond."
    else -> "Cool weather. Switch off the aircond and open the windows to save electricity."
}
