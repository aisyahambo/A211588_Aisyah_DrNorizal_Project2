package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 3: Bill Calculation (processing)
 * Works like a calculator: shows HOW the kWh becomes Ringgit, step by step,
 * and compares with last month. "Save Bill" ADDS the bill to the shared list.
 */
@Composable
fun CalculationScreen(
    draftBill: Bill?,
    previousBill: Bill?,
    onSaveClicked: () -> Unit,
    onEditClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val shapes = MaterialTheme.shapes

    if (draftBill == null) {
        Text(text = "No reading yet. Go back and enter your kWh.", modifier = Modifier.padding(20.dp))
        return
    }

    val kwh = draftBill.usageKwh
    val energyRate = if (kwh <= 1500) ENERGY_RATE_LOW else ENERGY_RATE_HIGH

    // SDG 7 "what if": how much would you save if you used 10% less?
    val reducedBill = calculateBill(0, draftBill.period, (kwh * 0.9).toInt())
    val saving = draftBill.total - reducedBill.total

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Here's how your bill is calculated",
            style = type.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )
        Text(
            text = "${draftBill.period} · $kwh kWh",
            style = type.bodyMedium,
            color = colors.onSurfaceVariant
        )

        // ---------- 1. Usage meter (progress bar) ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Usage meter", style = type.titleMedium, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { (kwh / 1000f).coerceAtMost(1f) },  // full bar = 1000 kWh
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "0 kWh", style = type.labelSmall)
                    Text(text = "1000 kWh", style = type.labelSmall)
                }
                Text(
                    text = if (kwh <= 600) {
                        "${600 - kwh} kWh left before the RM10 retail charge."
                    } else {
                        "${kwh - 600} kWh over 600 kWh, so the RM10 retail charge applies."
                    },
                    style = type.bodySmall
                )
            }
        }

        // ---------- 2. Step-by-step calculation ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Step-by-step", style = type.titleMedium, fontWeight = FontWeight.Bold)
                CalcRow("Energy", "$kwh kWh × ${formatRm(energyRate * 100)} sen", draftBill.energyCharge)
                CalcRow("Capacity", "$kwh kWh × ${formatRm(CAPACITY_RATE * 100)} sen", draftBill.capacityCharge)
                CalcRow("Network", "$kwh kWh × ${formatRm(NETWORK_RATE * 100)} sen", draftBill.networkCharge)
                CalcRow(
                    "Retail",
                    if (draftBill.retailCharge == 0.0) "Waived (600 kWh or less)" else "Fixed monthly charge",
                    draftBill.retailCharge
                )
                HorizontalDivider(color = colors.outlineVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Estimated total",
                        style = type.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "RM ${formatRm(draftBill.total)}",
                        style = type.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }
                Text(
                    text = "Estimate only. AFA, rebates and tax are not included.",
                    style = type.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // ---------- 3. Compare with last month ----------
        if (previousBill != null) {
            val diffKwh = kwh - previousBill.usageKwh
            val diffRm = draftBill.total - previousBill.total
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Compared with ${previousBill.period}", style = type.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = when {
                            diffKwh > 0 -> "▲ $diffKwh kWh more (+RM ${formatRm(diffRm)})"
                            diffKwh < 0 -> "▼ ${-diffKwh} kWh less (−RM ${formatRm(-diffRm)})"
                            else -> "Same usage as last month"
                        },
                        style = type.bodyMedium
                    )
                }
            }
        }

        // ---------- 4. SDG 7 saving tip ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer)
        ) {
            Text(
                text = "🌱 Use 10% less electricity and you save about RM ${formatRm(saving)} this month.",
                style = type.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }

        Button(onClick = onSaveClicked, modifier = Modifier.fillMaxWidth(), shape = shapes.medium) {
            Text("Save Bill", style = type.labelLarge)
        }
        OutlinedButton(onClick = onEditClicked, modifier = Modifier.fillMaxWidth(), shape = shapes.medium) {
            Text("Edit Reading", style = type.labelLarge)
        }
    }
}

/** One calculation line: name + formula on the left, amount on the right. */
@Composable
private fun CalcRow(label: String, formula: String, amount: Double) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                text = formula,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(text = "RM ${formatRm(amount)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
