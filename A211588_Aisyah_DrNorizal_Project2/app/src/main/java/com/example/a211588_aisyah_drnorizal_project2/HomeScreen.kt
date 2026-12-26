package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SCREEN 1: Home (dashboard, like the myTNB home page)
 * Shows account info, latest bill, usage chart and shortcuts.
 */
@Composable
fun HomeScreen(
    uiState: SmartBillUiState,
    onSubmitReadingClicked: () -> Unit,
    onViewBillClicked: (Int) -> Unit,
    onHistoryClicked: () -> Unit,
    onWeatherClicked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val latest = uiState.latestBill

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // ---------- Header (from Lab 3/4) ----------
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(shapes.small)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚡", fontSize = 25.sp)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = "Hi, ${uiState.customerName}!",
                    style = type.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Text(
                    text = "A211588_Aisyah_DrNorizal_Project2",
                    style = type.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "👤", fontSize = 23.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---------- Account / Amount Due card ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = colors.primary, contentColor = colors.onPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(text = "Account No: ${uiState.accountNo}", style = type.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Total Amount Due", style = type.titleMedium)
                Text(
                    text = "RM ${formatRm(uiState.totalUnpaid)}",
                    style = type.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                if (latest != null) {
                    Text(
                        text = "Latest: ${latest.period} · ${latest.usageKwh} kWh",
                        style = type.bodySmall,
                        color = colors.onPrimary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusChip(isPaid = latest.isPaid)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSubmitReadingClicked,
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.onPrimary, contentColor = colors.primary)
                    ) {
                        Text("Add Reading", style = type.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { if (latest != null) onViewBillClicked(latest.id) },
                        enabled = latest != null,
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                        border = BorderStroke(1.dp, colors.onPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onPrimary)
                    ) {
                        Text("View Bill", style = type.labelLarge)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---------- Usage chart (reads the bills list from the ViewModel) ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "My Usage (kWh)", style = type.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Average: ${uiState.averageKwh} kWh / month",
                    style = type.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                UsageChart(bills = uiState.bills)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---------- Quick Actions ----------
        Text(text = "Quick Actions", style = type.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard("➕", "Add Reading", colors.primaryContainer, onSubmitReadingClicked, Modifier.weight(1f))
            QuickActionCard("📋", "Bill History", colors.secondaryContainer, onHistoryClicked, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))
        QuickActionCard("🌤️", "Energy Weather", colors.tertiaryContainer, onWeatherClicked, Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(16.dp))

        // ---------- SDG 7 card ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🌱", fontSize = 32.sp)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(text = "SDG 7: Affordable & Clean Energy", style = type.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (latest != null) energyTip(latest.usageKwh) else "Add a reading to get a tip.",
                        style = type.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** Simple bar chart: one bar per bill (up to 6), oldest on the left. */
@Composable
fun UsageChart(bills: List<Bill>) {
    val recent = bills.take(6).reversed()
    val maxKwh = (recent.maxOfOrNull { it.usageKwh } ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth().height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        recent.forEach { bill ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${bill.usageKwh}", style = MaterialTheme.typography.labelSmall)
                // Bar height is proportional to usage (biggest bar = 100.dp)
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height((100f * bill.usageKwh / maxKwh).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(text = bill.period.take(3), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/** Clickable shortcut card that navigates to another screen. */
@Composable
fun QuickActionCard(
    emoji: String,
    title: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        }
    }
}
