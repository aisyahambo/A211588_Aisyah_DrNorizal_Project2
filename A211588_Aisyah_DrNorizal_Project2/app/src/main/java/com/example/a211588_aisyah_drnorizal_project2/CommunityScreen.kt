package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * SCREEN 7: Community Board (Firebase Firestore)
 * Shows bills that ALL users shared to the cloud, newest first.
 * Updates in real time through the snapshot listener in CommunityRepository.
 */
@Composable
fun CommunityScreen(
    communityUiState: CommunityUiState,
    currentName: String = "",
    onNameSaved: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------- Header + summary ----------
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "🌍 Community Saving Board", style = type.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Bills shared by SmartBill users. Together we save energy (SDG 7).",
                        style = type.bodySmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Posts: ${communityUiState.posts.size}", style = type.titleMedium)
                        Text(text = "Avg: ${communityUiState.averageKwh} kWh", style = type.titleMedium)
                    }
                }
            }
        }

        // ---------- Change display name ----------
        item {
            var nameInput by rememberSaveable { mutableStateOf(currentName) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Your display name: $currentName", style = type.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("New name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = { onNameSaved(nameInput) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save name")
                    }
                    Text(
                        text = "Bills you share from now on will show this name.",
                        style = type.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- Loading / error / empty ----------
        when {
            communityUiState.isLoading -> item {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(text = "Loading from the cloud...", modifier = Modifier.padding(top = 12.dp))
                }
            }
            communityUiState.errorMessage != null -> item {
                Text(text = "⚠️ ${communityUiState.errorMessage}", color = colors.error, style = type.bodyMedium)
            }
            communityUiState.posts.isEmpty() -> item {
                Text(
                    text = "No posts yet. Open a bill and tap \"Share to Community\".",
                    style = type.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // ---------- One card per Firestore document ----------
        items(communityUiState.posts) { post ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "👤 ${post.name}", style = type.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = "${post.period} · ${post.usageKwh} kWh", style = type.bodyMedium)
                        Text(
                            text = "Shared ${formatTime(post.timestamp)}",
                            style = type.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "RM ${formatRm(post.totalRm)}", style = type.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = levelEmoji(post.usageLevel) + " " + post.usageLevel, style = type.labelLarge)
                    }
                }
            }
        }
    }
}

/** 🟢 low, 🟡 moderate, 🔴 high */
private fun levelEmoji(level: String): String = when (level) {
    "Low" -> "🟢"
    "Moderate" -> "🟡"
    "High" -> "🔴"
    else -> "⚪"
}

/** 1765862400000 -> "16 Dec 2026, 10:00" */
private fun formatTime(timestamp: Long): String =
    if (timestamp == 0L) "-"
    else SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
