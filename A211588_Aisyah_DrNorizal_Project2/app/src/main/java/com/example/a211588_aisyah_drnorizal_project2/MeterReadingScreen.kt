package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * SCREEN 2: Submit Meter Reading (form input, like myTNB Self Meter Reading)
 * The text fields only hold temporary typing (rememberSaveable).
 * The ViewModel gets the values when "Calculate Bill" is pressed.
 */
@Composable
fun MeterReadingScreen(
    onCalculateClicked: (period: String, kwh: String) -> Boolean,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val shapes = MaterialTheme.shapes

    var periodInput by rememberSaveable { mutableStateOf("November 2026") }
    var kwhInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Enter this month's usage",
            style = type.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )
        Text(
            text = "Check the kWh on your meter. SmartBill will estimate your bill using the TNB tariff.",
            style = type.bodyMedium,
            color = colors.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = periodInput,
                    onValueChange = { periodInput = it },
                    label = { Text("Billing Period (e.g. November 2026)") },
                    singleLine = true,
                    shape = shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kwhInput,
                    onValueChange = { kwhInput = it },
                    label = { Text("Electricity Used (kWh)") },
                    singleLine = true,
                    shape = shapes.medium,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, style = type.bodySmall, color = colors.error)
        }

        Button(
            onClick = {
                val valid = onCalculateClicked(periodInput, kwhInput)
                errorMessage = if (valid) "" else "Please enter a billing period and a whole number of kWh above 0."
            },
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.medium
        ) {
            Text("Calculate Bill", style = type.labelLarge)
        }

        OutlinedButton(
            onClick = onCancelClicked,
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.medium
        ) {
            Text("Cancel", style = type.labelLarge)
        }
    }
}
