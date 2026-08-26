package com.chasposty.app.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.chasposty.app.data.MealEntry
import com.chasposty.app.util.formatDate
import com.chasposty.app.util.formatTime
import java.io.File

object CsvExporter {

    fun export(context: Context, entries: List<MealEntry>): Uri {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "chas_poisty_export.csv")
        file.writeText(buildCsv(entries))
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun buildCsv(entries: List<MealEntry>): String = buildString {
        appendLine("date,meal,scheduled_time,logged_time,status,source,description,snoozes")
        entries.forEach { entry ->
            val timestamp = entry.loggedAt ?: entry.scheduledAt
            appendLine(
                listOf(
                    timestamp?.let { formatDate(it) } ?: "",
                    entry.mealType.name,
                    entry.scheduledAt?.let { formatTime(it) } ?: "",
                    entry.loggedAt?.let { formatTime(it) } ?: "",
                    entry.status.name,
                    entry.foodSource?.name ?: "",
                    csvEscape(entry.description ?: ""),
                    entry.snoozeCount.toString()
                ).joinToString(",")
            )
        }
    }

    private fun csvEscape(value: String): String =
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
}
