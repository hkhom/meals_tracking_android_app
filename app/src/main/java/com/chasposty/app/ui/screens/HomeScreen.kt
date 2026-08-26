package com.chasposty.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chasposty.app.R
import com.chasposty.app.data.MealEntry
import com.chasposty.app.data.MealRepository
import com.chasposty.app.data.MealStatus
import com.chasposty.app.data.MealType
import com.chasposty.app.util.endOfTodayMillis
import com.chasposty.app.util.startOfDayMillis

@Composable
fun HomeScreen(repository: MealRepository, onSosClick: () -> Unit) {
    val entries by repository.entriesInRange(startOfDayMillis(), endOfTodayMillis())
        .collectAsState(initial = emptyList())

    val todaysByType = remember(entries) {
        entries.filter { it.mealType != MealType.SOS }.associateBy { it.mealType }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))

        listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER).forEach { type ->
            MealSlotRow(type = type, entry = todaysByType[type])
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onSosClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Text(stringResource(R.string.sos_button), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun MealSlotRow(type: MealType, entry: MealEntry?) {
    val statusLabel = when (entry?.status) {
        MealStatus.LOGGED -> stringResource(R.string.status_logged)
        MealStatus.MISSED -> stringResource(R.string.status_missed)
        MealStatus.PENDING -> stringResource(R.string.status_pending)
        null -> "—"
    }
    val statusColor = when (entry?.status) {
        MealStatus.LOGGED -> MaterialTheme.colorScheme.primary
        MealStatus.MISSED -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(type.labelRes), style = MaterialTheme.typography.bodyLarge)
        Text(statusLabel, color = statusColor, style = MaterialTheme.typography.labelLarge)
    }
}
