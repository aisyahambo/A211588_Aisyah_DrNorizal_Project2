package com.example.a211588_aisyah_drnorizal_project2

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SCREEN 5: Bill Details (item detail)
 * Looks like an official bill statement for the bill chosen in the ViewModel.
 * "Mark as Paid" changes the list, so Home and History update too.
 */
@Composable
fun BillDetailsScreen(
    bill: Bill?,
    customerName: String,
    accountNo: String,
    onPayClicked: (Int) -> Unit,
    onBackHomeClicked: () -> Unit,
    onDeleteClicked: (Int) -> Unit = {},
    onShareClicked: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val shapes = MaterialTheme.shapes

    if (bill == null) {
        Text(text = "Loading bill...", modifier = Modifier.padding(20.dp))
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------- 1. Status banner (colour changes with isPaid) ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (bill.isPaid) colors.tertiaryContainer else colors.errorContainer,
                contentColor = if (bill.isPaid) colors.onTertiaryContainer else colors.onErrorContainer
            )
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = if (bill.isPaid) "✅" else "⏰", fontSize = 28.sp)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = if (bill.isPaid) "Bill paid" else "Payment due",
                        style = type.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (bill.isPaid) "Thank you for paying on time!" else "Please pay before the due date.",
                        style = type.bodySmall
                    )
                }
            }
        }

        // ---------- 2. Bill statement ----------
        OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = shapes.large) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "BILL STATEMENT", style = type.labelLarge, color = colors.onSurfaceVariant)
                Text(text = "⚡ ${bill.period}", style = type.titleLarge, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = colors.outlineVariant)
                DetailRow("Bill No.", "#${bill.id}")
                DetailRow("Customer", customerName)
                DetailRow("Account No.", accountNo)
                DetailRow("Usage", "${bill.usageKwh} kWh (${usageLevel(bill.usageKwh)})")
                HorizontalDivider(color = colors.outlineVariant)
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Total Amount", style = type.bodyMedium, color = colors.onSurfaceVariant)
                    Text(
                        text = "RM ${formatRm(bill.total)}",
                        style = type.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }
            }
        }

        // ---------- 3. Energy tip ----------
        Text(text = "🌱 " + energyTip(bill.usageKwh), style = type.bodyMedium, color = colors.onSurfaceVariant)

        Button(
            onClick = { onPayClicked(bill.id) },
            enabled = !bill.isPaid,
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.medium
        ) {
            Text(if (bill.isPaid) "Bill Paid ✓" else "Mark as Paid", style = type.labelLarge)
        }

        // Project 2: send this bill to the Firestore Community Board
        OutlinedButton(onClick = { onShareClicked(bill.id) }, modifier = Modifier.fillMaxWidth(), shape = shapes.medium) {
            Text("🌍 Share to Community", style = type.labelLarge)
        }

        OutlinedButton(onClick = onBackHomeClicked, modifier = Modifier.fillMaxWidth(), shape = shapes.medium) {
            Text("Back to Home", style = type.labelLarge)
        }

        // Lab 5: removes this bill from the Room database
        TextButton(onClick = { onDeleteClicked(bill.id) }, modifier = Modifier.fillMaxWidth()) {
            Text("Delete Bill", style = type.labelLarge, color = colors.error)
        }
    }
}
