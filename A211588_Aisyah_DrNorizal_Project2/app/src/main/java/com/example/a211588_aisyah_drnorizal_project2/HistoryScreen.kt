package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 4: Bill History (summary list)
 * Shows EVERY bill in the ViewModel's list, including ones the user just added.
 * Tap a bill to open Bill Details.
 */
@Composable
fun HistoryScreen(
    uiState: SmartBillUiState,
    onBillClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------- Summary card (first item of the list) ----------
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryValue("Bills", "${uiState.bills.size}")
                    SummaryValue("Avg kWh", "${uiState.averageKwh}")
                    SummaryValue("Unpaid", "RM ${formatRm(uiState.totalUnpaid)}")
                }
            }
        }

        // ---------- Message when Room has no bills yet ----------
        if (uiState.bills.isEmpty()) {
            item {
                Text(
                    text = "No bills yet. Add a meter reading to start.",
                    style = type.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // ---------- One card per bill ----------
        items(uiState.bills) { bill ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBillClicked(bill.id) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = bill.period, style = type.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${bill.usageKwh} kWh · ${usageLevel(bill.usageKwh)}",
                            style = type.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "RM ${formatRm(bill.total)}", style = type.titleMedium, fontWeight = FontWeight.Bold)
                        StatusChip(isPaid = bill.isPaid)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
