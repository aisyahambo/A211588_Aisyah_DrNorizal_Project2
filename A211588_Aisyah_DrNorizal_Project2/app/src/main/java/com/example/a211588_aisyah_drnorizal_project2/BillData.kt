package com.example.a211588_aisyah_drnorizal_project2

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

/*
 * TARIFF RATES (TNB domestic tariff from 1 July 2025, SIMPLIFIED for this project)
 * Not included: AFA, Energy Efficiency Incentive, KWTBB, service tax.
 * To change the calculation, change these numbers.
 */
const val ENERGY_RATE_LOW = 0.2703   // RM per kWh if usage is 1500 kWh or less
const val ENERGY_RATE_HIGH = 0.3703  // RM per kWh if usage is above 1500 kWh
const val CAPACITY_RATE = 0.0455     // RM per kWh
const val NETWORK_RATE = 0.1285      // RM per kWh
const val RETAIL_CHARGE = 10.0       // RM per month (waived if usage is 600 kWh or less)

/**
 * ENTITY (Lab 5, Part 2.1)
 * @Entity turns this data class into a table called "bills" in the Room database.
 * Each Bill object = one row. Each val = one column.
 */
@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true)  // Room gives each new bill a unique id (1, 2, 3...)
    val id: Int = 0,
    val period: String,          // e.g. "November 2026"
    val usageKwh: Int,           // electricity used that month
    val energyCharge: Double,
    val capacityCharge: Double,
    val networkCharge: Double,
    val retailCharge: Double,
    val isPaid: Boolean = false
) {
    // Calculated from the other fields (not saved as a column, because it has no stored value)
    val total: Double
        get() = energyCharge + capacityCharge + networkCharge + retailCharge
}

/** CALCULATION: turns kWh into a Bill with every charge filled in. */
fun calculateBill(id: Int, period: String, usageKwh: Int): Bill {
    val energyRate = if (usageKwh <= 1500) ENERGY_RATE_LOW else ENERGY_RATE_HIGH
    return Bill(
        id = id,
        period = period,
        usageKwh = usageKwh,
        energyCharge = usageKwh * energyRate,
        capacityCharge = usageKwh * CAPACITY_RATE,
        networkCharge = usageKwh * NETWORK_RATE,
        retailCharge = if (usageKwh <= 600) 0.0 else RETAIL_CHARGE
    )
}

/** Formats money with 2 decimal places, e.g. 123.4 -> "123.40" */
fun formatRm(amount: Double): String = String.format(Locale.US, "%.2f", amount)

/** Usage level used for the SDG 7 energy tips. */
fun usageLevel(kwh: Int): String = when {
    kwh <= 300 -> "Low"
    kwh <= 600 -> "Moderate"
    else -> "High"
}

/** A tip that matches how much electricity was used. */
fun energyTip(kwh: Int): String = when (usageLevel(kwh)) {
    "Low" -> "Great job! Your usage is low. Keep switching off appliances you are not using."
    "Moderate" -> "Set your air-conditioner to 24–25°C and use a timer to save more."
    else -> "High usage! Check old appliances, unplug chargers and use LED lights."
}

/**
 * UI STATE: everything the 5 screens need to show.
 * The ViewModel owns ONE copy of this and every screen reads it.
 */
data class SmartBillUiState(
    val customerName: String = "Aisyah",
    val accountNo: String = "2200 1158 8001",
    val bills: List<Bill> = sampleBills(),   // newest bill first
    val draftBill: Bill? = null,             // calculated but not saved yet (Screen 3)
    val selectedBillId: Int? = null          // which bill Screen 5 shows
) {
    val latestBill: Bill?
        get() = bills.firstOrNull()

    val selectedBill: Bill?
        get() = bills.find { it.id == selectedBillId }

    val totalUnpaid: Double
        get() = bills.filter { !it.isPaid }.sumOf { it.total }

    val averageKwh: Int
        get() = if (bills.isEmpty()) 0 else bills.sumOf { it.usageKwh } / bills.size
}

/** Sample data, used only for the @Preview functions (the real app reads from Room). */
fun sampleBills(): List<Bill> = listOf(
    calculateBill(id = 3, period = "October 2026", usageKwh = 412),
    calculateBill(id = 2, period = "September 2026", usageKwh = 455).copy(isPaid = true),
    calculateBill(id = 1, period = "August 2026", usageKwh = 520).copy(isPaid = true)
)
