package com.chasposty.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chasposty.app.R
import com.chasposty.app.data.MealEntry
import com.chasposty.app.data.MealRepository
import com.chasposty.app.data.MealStatus
import com.chasposty.app.export.CsvExporter
import com.chasposty.app.util.formatDate
import com.chasposty.app.util.formatTime
import com.chasposty.app.util.startOfDayMillis
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class HistoryFilter(val labelRes: Int, val daysBack: Long?) {
    TODAY(R.string.history_filter_today, 0),
    WEEK(R.string.history_filter_week, 7),
    MONTH(R.string.history_filter_month, 30),
    ALL(R.string.history_filter_all, null)
}

@Composable
fun HistoryScreen(repository: MealRepository) {
    var filter by remember { mutableStateOf(HistoryFilter.WEEK) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val startMillis = filter.daysBack?.let { startOfDayMillis(it) } ?: 0L
    val endMillis = Long.MAX_VALUE

    val entries by repository.entriesInRange(startMillis, endMillis)
        .collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.history_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HistoryFilter.entries.forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(stringResource(f.labelRes)) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        if (entries.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.history_empty))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(entries) { entry -> HistoryRow(entry) }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                scope.launch {
                    val currentEntries = repository.entriesInRange(startMillis, endMillis).first()
                    val uri = CsvExporter.export(context, currentEntries)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.export_csv)))
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(stringResource(R.string.export_csv))
        }
    }
}

@Composable
private fun HistoryRow(entry: MealEntry) {
    val timestamp = entry.loggedAt ?: entry.scheduledAt ?: 0L
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(stringResource(entry.mealType.labelRes), style = MaterialTheme.typography.bodyLarge)
            Text(entry.description ?: "", style = MaterialTheme.typography.bodyMedium)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${formatDate(timestamp)} ${formatTime(timestamp)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                when (entry.status) {
                    MealStatus.LOGGED -> stringResource(R.string.status_logged)
                    MealStatus.MISSED -> stringResource(R.string.status_missed)
                    MealStatus.PENDING -> stringResource(R.string.status_pending)
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
