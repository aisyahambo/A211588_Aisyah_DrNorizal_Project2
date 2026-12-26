package com.example.a211588_aisyah_drnorizal_project2

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * SCREEN 6: Energy Weather (Web API + GPS Sensor)
 * 1. "Use my location" asks for location permission (if needed).
 * 2. The ViewModel reads the GPS sensor -> latitude & longitude.
 * 3. The ViewModel sends them to the Open-Meteo API -> live weather.
 */
@Composable
fun EnergyWeatherScreen(
    weatherUiState: WeatherUiState,
    onRefreshClicked: () -> Unit,
    onUseLocationClicked: () -> Unit = {},
    onPermissionDenied: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Shows Android's "Allow location?" popup. The result comes back in this lambda.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }   // true if FINE or COARSE was allowed
        if (granted) onUseLocationClicked() else onPermissionDenied()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Today's weather & energy",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Choose what to show based on the current state
        when (weatherUiState) {
            is WeatherUiState.Loading -> LoadingContent()
            is WeatherUiState.Success -> WeatherContent(weatherUiState)
            is WeatherUiState.Error -> ErrorContent(weatherUiState.message)
        }

        // ---------- SENSOR button ----------
        Button(
            onClick = {
                if (hasLocationPermission(context)) {
                    onUseLocationClicked()                 // already allowed -> read GPS now
                } else {
                    permissionLauncher.launch(             // not allowed yet -> ask the user
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("📍 Use my location", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(onClick = onRefreshClicked, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
            Text("🔄 Refresh", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** true if the user has already allowed FINE or COARSE location. */
fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun LoadingContent() {
    Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Text(text = "Loading...", modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ErrorContent(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "⚠️ Could not load weather", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun WeatherContent(state: WeatherUiState.Success) {
    val weather = state.weather
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    // ---------- Big temperature card ----------
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colors.primary, contentColor = colors.onPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "📍 ${state.placeName}", style = type.bodyMedium)
            Text(text = "${weather.temperature ?: "-"}°C", style = type.displayMedium, fontWeight = FontWeight.Bold)
            Text(text = weatherDescription(weather.weatherCode), style = type.titleMedium)
            Text(text = "Updated: ${weather.time ?: "-"}", style = type.labelSmall)
        }
    }

    // ---------- Details (includes the GPS coordinates) ----------
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailRow("Latitude", String.format(Locale.US, "%.4f", state.latitude))
            DetailRow("Longitude", String.format(Locale.US, "%.4f", state.longitude))
            DetailRow("Humidity", "${weather.humidity ?: "-"}%")
            DetailRow("Sunlight (solar)", "${weather.solarRadiation ?: "-"} W/m²")
            DetailRow("Solar potential", solarLevel(weather.solarRadiation))
            DetailRow("Day / Night", if (weather.isDay == 1) "Day" else "Night")
        }
    }

    // ---------- SDG 7 tip ----------
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(text = "🌱 " + weatherEnergyTip(weather.temperature), style = type.bodyMedium)
        }
    }
}
